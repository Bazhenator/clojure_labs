(ns booking.booking-test
  (:require [clojure.test :refer [deftest is]]
            [clojure.test.check.clojure-test :refer [defspec]]
            [clojure.test.check.generators :as gen]
            [clojure.test.check.properties :as prop]
            [booking.core :as core]
            [booking.routes :as routes]
            [booking.passengers :as passengers]))

;; ---------------------------------------------------------------
;; Часть A. Детерминированные тесты.
;; ---------------------------------------------------------------

(deftest single-booking
  (let [g (-> routes/empty-map (routes/route "A" "B" 10 3))
        r (core/book-tickets g {:id 1 :from "A" :to "B" :n 2})]
    (is (= {:id 1 :path ["A" "B"] :n 2 :price 10 :total-price 20}
           r))
    (is (= 1 (get-in (routes/snapshot g) ["A" "B" :tickets])))))

(deftest failed-booking-changes-nothing
  (let [g (-> routes/empty-map (routes/route "A" "B" 10 3))
        before (routes/snapshot g)
        r (core/book-tickets g {:id 1 :from "A" :to "B" :n 5})
        after (routes/snapshot g)]
    (is (= {:id 1 :error :no-route}
           r))
    (is (= before after))))

(deftest concurrent-bookings
  (let [g (-> routes/empty-map (routes/route "A" "B" 10 3))
        requests (mapv (fn [i] {:id i :from "A" :to "B" :n 1}) (range 1 6))
        results (core/run-bookings g requests)]
    (is (= 3 (count (remove :error results))))
    (is (= 2 (count (filter :error results))))
    (is (= 0 (get-in (routes/snapshot g) ["A" "B" :tickets])))))

(deftest concurrent-bookings-commute
  (let [g (-> routes/empty-map (routes/route "A" "B" 10 3))
        requests (mapv (fn [i] {:id i :from "A" :to "B" :n 1}) (range 1 6))
        results (core/run-bookings g requests core/book-tickets-commute)]
    (is (= 3 (count (remove :error results))))
    (is (= 2 (count (filter :error results))))
    (is (= 0 (get-in (routes/snapshot g) ["A" "B" :tickets])))))

;; ---------------------------------------------------------------
;; Часть B. Чистый предикат сверки отчёта.
;; ---------------------------------------------------------------

(defn path-edges [path]
  (partition 2 1 path))

;; Свойство 1: ровно один итог на запрос, с тем же id, без лишних
(defn ids-match? [requests results]
  (and (= (count requests) (count results))
       (= (map :id requests) (map :id results))))

;; Свойство 2: путь из from в to, все сегменты существуют,
;; цены сходятся с графом
(defn valid-path? [before {:keys [from to n]} {:keys [path price total-price] :as result}]  ;; before - snapshot
  (or (= :no-route (:error result))
      (and (= from (first path))
           (= to (last path))
           (= n (:n result))
           (every? (fn [[a b]] (some? (get-in before [a b]))) (path-edges path))
           (= price (reduce + (map (fn [[a b]] (get-in before [a b :price]))
                                   (path-edges path))))
           (= total-price (* n price)))))

;; Свойство 3: остатки целые и неотрицательные, списано ровно столько,
;; сколько продано (с учётом повторных вхождений сегмента в путь)
(defn sold-on-edge [results a b]
  (reduce + 0 (for [r (remove :error results) ;; 0 for flight without sells
                    [x y] (path-edges (:path r))
                    :when (= [x y] [a b])]
                (:n r))))

(defn all-edges [graph]  ;; список всех рейсов сети парами
  (for [[a outs] graph
        [b _] outs]
    [a b]))

(defn tickets-conserved? [before after results]  ;; остаток целый, не меньше 0, и было - стало = продано
  (every? (fn [[a b]]
            (let [was (get-in before [a b :tickets])
                  now (get-in after [a b :tickets])]
              (and (integer? now)
                   (>= now 0)
                   (= (- was now) (sold-on-edge results a b)))))
          (all-edges before)))

(defn reconciled? [{:keys [requests before results after]}] ;; три свойства вместе (проверка согласованности)
  (and (ids-match? requests results)
       (every? (fn [[req res]] (valid-path? before req res))
               (map vector requests results))
       (tickets-conserved? before after results)))

(defn series-gen [graph]
  (gen/bind (gen/choose 1 40)
            (fn [k] (passengers/requests-gen graph k 5))))

;; Топология одна и та же, поэтому для генератора достаточно одной сети;
;; для каждого случая создаётся НОВАЯ сеть со своими ref.
(def topology (routes/make-network))

(defn run-series [book-fn requests]
  (let [g (routes/make-network)
        before (routes/snapshot g)
        results (core/run-bookings g requests book-fn)
        after (routes/snapshot g)]
    {:requests requests :before before :results results :after after}))

(defspec alter-bookings-reconcile 100
  (prop/for-all [requests (series-gen topology)]
    (reconciled? (run-series core/book-tickets requests))))

;; ---------------------------------------------------------------
;; Часть C. Те же свойства для commute + сверка общей статистики.
;; ---------------------------------------------------------------

(defspec commute-bookings-reconcile 100
  (prop/for-all [requests (series-gen topology)]
    (reconciled? (run-series core/book-tickets-commute requests))))

(defn sales-match? [results sales]
  (let [ok (remove :error results)]
    (= sales {:bookings (count ok)
              :tickets (reduce + 0 (map :n ok))
              :revenue (reduce + 0 (map :total-price ok))})))

(defspec sales-statistics-match 100
  (prop/for-all [requests (series-gen topology)]
    (every? (fn [book-fn]
              (core/reset-sales!)
              (let [{:keys [results]} (run-series book-fn requests)]
                (sales-match? results @core/sales)))
            [core/book-tickets core/book-tickets-commute])))
