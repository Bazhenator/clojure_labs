(ns booking.core
  (:require [booking.routes :as routes]
            [booking.search :as search]
            [booking.passengers :as passengers]))

;; ---------------------------------------------------------------
;; Диагностика (часть B). Atom меняется и внутри dosync: он считает
;; ПОПЫТКИ выполнения тела транзакции, а не успешные брони.
;; ---------------------------------------------------------------

(def zero-stats {:requests 0           ; logical reqs
                 :attempts 0           ; dosync exec
                 :explicit-retries 0}) ; ручные повторы из-за нехватки билетов (часть C)

(def stats (atom zero-stats))

(defn reset-stats! []
  (reset! stats zero-stats))

(defn stm-retries
  "Автоматические повторы STM = попытки - запросы - явные повторы
   (каждый явный повтор сам начинает новую попытку)."
  [{:keys [requests attempts explicit-retries]}]
  (- attempts requests explicit-retries))

;; Общая статистика продаж (TODO C): ref, обновляется в той же
;; транзакции, что и списание билетов, и только при успехе.
(def zero-sales {:bookings 0 :tickets 0 :revenue 0})

(def sales (ref zero-sales))

(defn reset-sales! []
  (dosync (ref-set sales zero-sales)))

(defn- record-sale [s n total]
  (-> s
      (update :bookings inc)
      (update :tickets + n)
      (update :revenue + total)))

;; ---------------------------------------------------------------
;; Часть A. Бронирование через alter.
;; если другая транзакция успела изменить этот же ref, будет конфликт,
;; и STM перезапустит нашу транзакцию.
;; ---------------------------------------------------------------

(defn book-tickets [graph {:keys [id from to n] :as request}]
  (swap! stats update :requests inc)
  (dosync
    (swap! stats update :attempts inc)
    (let [snap  (routes/snapshot graph)
          route (search/find-route snap from to n)]
      (if (nil? route)
        {:id id :error :no-route}
        (let [{:keys [path price]} route]
          (doseq [[a b] (partition 2 1 path)]
            (alter (get-in graph [a b :tickets]) - n))
          ;; счётчик продаж коммутативен, поэтому commute: он не
          ;; создаёт лишних конфликтов между независимыми бронями
          (commute sales record-sale n (* n price))
          {:id id :path path :n n :price price :total-price (* n price)})))))

;; ---------------------------------------------------------------
;; Часть C. Бронирование через commute.
;; commute не создаёт конфликта записи, поэтому к моменту фиксации
;; билетов может уже не хватить. Тогда валидатор ref отклоняет
;; отрицательный остаток (IllegalStateException), транзакция целиком
;; отменяется, и мы повторяем бронирование вручную.
;; ---------------------------------------------------------------

(defn- book-once-commute [graph {:keys [id from to n]}]
  (dosync
    (swap! stats update :attempts inc)
    (let [snap  (routes/snapshot graph)
          route (search/find-route snap from to n)]
      (if (nil? route)
        {:id id :error :no-route}
        (let [{:keys [path price]} route]
          (doseq [[a b] (partition 2 1 path)]
            (commute (get-in graph [a b :tickets]) - n))
          (commute sales record-sale n (* n price))
          {:id id :path path :n n :price price :total-price (* n price)})))))

(defn book-tickets-commute [graph request]
  (swap! stats update :requests inc)
  ;; recur нельзя писать внутри try, поэтому try только вычисляет
  ;; результат или метку ::short, а решение о повторе принимаем снаружи.
  (loop []
    (let [result (try
                   (book-once-commute graph request)
                   (catch IllegalStateException _ ::short))]
      (if (= result ::short)
        (do (swap! stats update :explicit-retries inc)
            (recur))
        result))))

;; ---------------------------------------------------------------
;; Запуск
;; ---------------------------------------------------------------

(defn run-bookings
  "Returns an immutable ledger (one result per request, in input order).
   Optional book-fn (default book-tickets) and delay-ms between starts."
  ([graph requests]
   (run-bookings graph requests book-tickets 0))
  ([graph requests book-fn]
   (run-bookings graph requests book-fn 0))
  ([graph requests book-fn delay-ms]
   (let [jobs (mapv (fn [request]
                      (when (pos? delay-ms) (Thread/sleep (long delay-ms)))
                      (future (book-fn graph request)))
                    requests)]
     (mapv deref jobs))))

(defn run
  ([k max-group seed]
   (run k max-group seed book-tickets))
  ([k max-group seed book-fn]
   (let [graph (routes/make-network)
         requests (passengers/random-passengers graph k max-group seed)
         before (routes/snapshot graph)
         results (run-bookings graph requests book-fn)]
     {:requests requests :before before :results results
      :after (routes/snapshot graph)})))

;; ---------------------------------------------------------------
;; Эксперименты (части B и C)
;; ---------------------------------------------------------------

(defn experiment
  "Одна серия: k клиентов, группы до max-group, задержка между стартами (мс).
   Возвращает счётчики и время в мс."
  [book-fn k max-group seed delay-ms]
  (let [graph (routes/make-network)
        requests (passengers/random-passengers graph k max-group seed)
        _ (reset-stats!)
        start (System/nanoTime)
        results (run-bookings graph requests book-fn delay-ms)
        ms (/ (- (System/nanoTime) start) 1e6)
        s @stats]
    (assoc s
           :stm-retries (stm-retries s)
           :booked (count (remove :error results))
           :time-ms (Math/round ^double ms))))

(defn compare-impls
  "Сравнивает alter и commute на одинаковых сериях (один и тот же seed)."
  [k max-group seed delay-ms]
  {:alter   (experiment book-tickets k max-group seed delay-ms)
   :commute (experiment book-tickets-commute k max-group seed delay-ms)})

(defn -main [& _]
  (doseq [[k g d] [[10 2 0] [50 3 0] [200 1 0] [200 5 0] [500 5 0] [200 5 1]]]
    (println "k =" k " max-group =" g " delay-ms =" d)
    (doseq [[impl r] (compare-impls k g 42 d)]
      (println "  " impl r)))
  (shutdown-agents))
