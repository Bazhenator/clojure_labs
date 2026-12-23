(ns labs.task3-test
  (:require [clojure.test :refer [deftest is testing]]
            [labs.task3 :refer [integral-naive integral-memo integral-lazy]]))

(def makers {"naive" integral-naive "memo" integral-memo "lazy" integral-lazy})

(defn- close? [a b eps] (< (Math/abs (- a b)) eps))

(defn- counting [f counter]
  (fn [t] (swap! counter inc) (f t)))

(deftest exact-for-linear-functions
  ;; Метод трапеций точен для линейных функций, в том числе на остатке.
  (doseq [[name make] makers]
    (testing name
      (let [F (make (fn [t] (+ (* 2 t) 1)) 0.01)]
        (is (= 0.0 (F 0)))
        (is (close? (+ (* 0.537 0.537) 0.537) (F 0.537) 1e-12))
        (is (close? 12.0 (F 3) 1e-9))))))

(deftest all-variants-agree
  (let [f  (fn [t] (Math/sin t))
        Fs (map (fn [make] (make f 0.001)) (vals makers))]
    (doseq [x [0 0.0005 0.537 1 2.71828 3.14159]]
      (let [vs (map (fn [F] (F x)) Fs)]
        (is (every? (fn [v] (close? v (first vs) 1e-9)) vs) (str "x = " x))))))

(deftest second-order-accuracy
  ;; Если уменьшить dx вдвое, ошибка должна уменьшиться примерно в 4 раза.
  ;; x = 0.537 НЕ лежит на сетке — значит, остаток учитывается правильно.
  (let [f     (fn [t] (* t t))
        exact (/ (* 0.537 0.537 0.537) 3)]
    (doseq [[name make] makers]
      (testing name
        (let [e1 (Math/abs (- exact ((make f 0.01) 0.537)))
              e2 (Math/abs (- exact ((make f 0.005) 0.537)))]
          (is (< e1 1e-4))
          (is (< 3.5 (/ e1 e2) 4.5)))))))

(deftest grid-is-reused
  ;; Повторные вызовы memo/lazy вызывают f только для остаточной трапеции.
  (doseq [make [integral-memo integral-lazy]]
    (let [counter (atom 0)
          F       (make (counting (fn [t] (* t t)) counter) 0.01)]
      (F 5.0)
      (let [before @counter]
        (F 4.537)
        (F 2.2)
        (is (<= (- @counter before) 4))))))

(deftest far-point-does-not-overflow-stack
  (doseq [make [integral-memo integral-lazy]]
    (is (close? 50.0 ((make (fn [t] t) 0.0001) 10.0) 1e-6))))

(deftest negative-x-is-rejected
  (doseq [make (vals makers)]
    (is (thrown? clojure.lang.ExceptionInfo ((make identity 0.1) -1)))))
