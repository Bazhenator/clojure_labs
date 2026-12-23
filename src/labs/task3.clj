(ns labs.task3
  "Задача 3. Численное интегрирование методом трапеций:
  F(x) = интеграл от 0 до x функции f(t) dt.
  3.0 — наивный вариант, 3.1 — мемоизация, 3.2 — ленивая последовательность.")

;; ---------------------------------------------------------------
;; Calculators
;; ---------------------------------------------------------------

(defn- trapezoid
  "Площадь одной трапеции под f на отрезке [a, b]."
  [f a b]
  (* (- b a) (/ (+ (f a) (f b)) 2)))

(defn- split-x
  "Раскладывает x = n*dx + r (0 <= r < dx). Возвращает [n узел-n*dx]."
  [x dx]
  (when (neg? x)
    (throw (ex-info "Ожидается x >= 0" {:x x})))
  (let [n (long (Math/floor (/ x dx)))]
    [n (* n dx)]))

;; ---------------------------------------------------------------
;; 3.0. Наивно: при каждом вызове заново складываем все трапеции.
;; ---------------------------------------------------------------

(defn integral-naive
  "Возвращает функцию F(x), которая каждый раз считает интеграл с нуля."
  [f dx]
  (fn [x]
    (let [[n xn] (split-x x dx)
          full   (reduce + 0.0
                         (map (fn [i] (trapezoid f (* i dx) (* (inc i) dx)))
                              (range n)))]
      (+ full (trapezoid f xn x)))))

;; ---------------------------------------------------------------
;; 3.1. Мемоизация: запоминаем S(n) = интеграл от 0 до n*dx.
;; S(0) = 0, S(n) = S(n-1) + трапеция [(n-1)dx, n*dx].
;; ---------------------------------------------------------------

(defn integral-memo
  "Возвращает F(x), которая запоминает накопленные суммы в узлах сетки."
  [f dx]
  (let [sum-to (memoize
                (fn [self n]
                  (if (zero? n)
                    0.0
                    (+ (self self (dec n))
                       (trapezoid f (* (dec n) dx) (* n dx))))))
        s      (fn [n] (sum-to sum-to n))]
    (fn [x]
      (let [[n xn] (split-x x dx)]
        ;; Прогрев 
        (run! s (range 0 n 100))
        (+ (s n) (trapezoid f xn x))))))

;; ---------------------------------------------------------------
;; 3.2. Ленивая бесконечная последовательность
;; F(0), F(dx), F(2dx), ... — каждый элемент считается один раз.
;; ---------------------------------------------------------------

(defn- grid-sums
  "Ленивая последовательность накопленных сумм, начиная с узла i,
  где acc — уже накопленная сумма до узла i."
  [f dx i acc]
  (lazy-seq
   (cons acc
         (grid-sums f dx (inc i)
                    (+ acc (trapezoid f (* i dx) (* (inc i) dx)))))))

(defn integral-lazy
  "Возвращает F(x), которая берёт готовую сумму из ленивой последовательности."
  [f dx]
  (let [sums (grid-sums f dx 0 0.0)]
    (fn [x]
      (let [[n xn] (split-x x dx)]
        (+ (nth sums n) (trapezoid f xn x))))))

;; ---------------------------------------------------------------
;; Demo
;; ---------------------------------------------------------------

(defn- counting
  "Обёртка над f, которая считает свои вызовы в атоме counter."
  [f counter]
  (fn [t]
    (swap! counter inc)
    (f t)))

(defn -main [& _]
  (let [f     (fn [t] (* t t))
        exact (fn [x] (/ (* x x x) 3))
        dx    0.01]
    (println "f(t) = t^2, dx =" dx)
    (doseq [x [0 0.5 0.537 1 2]]
      (println (format "x = %-6s точно = %.8f  наивно = %.8f  memo = %.8f  lazy = %.8f"
                       x (double (exact x))
                       ((integral-naive f dx) x)
                       ((integral-memo f dx) x)
                       ((integral-lazy f dx) x))))
    (println "\nСколько раз вызывается f при 100 вызовах F (график от 0 до 10 с шагом 0.1):")
    (doseq [[name make] [["наивно" integral-naive]
                         ["memo  " integral-memo]
                         ["lazy  " integral-lazy]]]
      (let [counter (atom 0)
            F       (make (counting f counter) dx)]
        (doseq [k (range 1 101)] (F (* k 0.1)))
        (println name "->" @counter "вызовов f")))))
