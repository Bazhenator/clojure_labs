(ns labs.task1
  "Задача 1. Мини-интерпретатор λ-исчисления:
  представление термов, свободные переменные и подстановка."
  (:require [clojure.set :as set]))

;; ---------------------------------------------------------------
;; 1. Представление λ-термов
;; ---------------------------------------------------------------

(defn variable [x]
  [:var x])

(defn lambda [x body]
  [:lambda x body])

(defn app [f x]
  [:app f x])

(defn variable? [term]
  (= :var (first term)))

(defn lambda? [term]
  (= :lambda (first term)))

(defn app? [term]
  (= :app (first term)))

;; ---------------------------------------------------------------
;; ПУНКТ 1a. Свободные переменные (free-vars)
;;   FV(x)    = {x}
;;   FV(M N)  = FV(M) ∪ FV(N)
;;   FV(λx.M) = FV(M) \ {x}
;; ---------------------------------------------------------------

(defn free-vars [term]
  (cond
    (variable? term)
    (let [[_ x] term]
      #{x})

    (app? term)
    (let [[_ f arg] term]
      (set/union (free-vars f) (free-vars arg)))

    (lambda? term)
    (let [[_ x body] term]
      (disj (free-vars body) x))

    :else
    (throw (ex-info "Неизвестный вид терма" {:term term}))))

;; ---------------------------------------------------------------
;; ПУНКТ 1b. Наивная подстановка (naive-substitute): term[x := replacement]
;;   x[x := N]      = N
;;   y[x := N]      = y                  (y ≠ x)
;;   (M1 M2)[x := N] = M1[x := N] M2[x := N]
;;   (λx.M)[x := N] = λx.M               (x связана — дальше не идём)
;;   (λy.M)[x := N] = λy.(M[x := N])     (y ≠ x, захват возможен)
;; ---------------------------------------------------------------

(defn naive-substitute [term x replacement]
  (cond
    (variable? term)
    (let [[_ y] term]
      (if (= y x) replacement term))

    (app? term)
    (let [[_ f arg] term]
      (app (naive-substitute f x replacement)
           (naive-substitute arg x replacement)))

    (lambda? term)
    (let [[_ y body] term]
      (if (= y x)
        term
        (lambda y (naive-substitute body x replacement))))

    :else
    (throw (ex-info "Неизвестный вид терма" {:term term}))))

;; ---------------------------------------------------------------
;; Подстановка без захвата переменных (с α-переименованием).
;; Если параметр λy свободно входит в replacement и x реально
;; встречается в теле, переименовываем y в свежее имя y', которого
;; нет ни в replacement, ни в теле.
;; ---------------------------------------------------------------

(defn- all-vars [term]
  (cond
    (variable? term) #{(second term)}
    (app? term)      (let [[_ f arg] term] (set/union (all-vars f) (all-vars arg)))
    (lambda? term)   (let [[_ y body] term] (conj (all-vars body) y))))

(defn- new-var [base seen]
  (loop [i 1]
    (let [candidate (symbol (str base i))]
      (if (contains? seen candidate)
        (recur (inc i))
        candidate))))

(defn substitute [term x replacement]
  (cond
    (variable? term)
    (naive-substitute term x replacement)

    (app? term)
    (let [[_ f arg] term]
      (app (substitute f x replacement)
           (substitute arg x replacement)))

    (lambda? term)
    (let [[_ y body] term]
      (cond
        (= y x) term

        (and (contains? (free-vars replacement) y)
             (contains? (free-vars body) x))
        (let [y' (new-var y (set/union (all-vars body)
                                       (all-vars replacement)
                                       #{x}))
              body' (substitute body y (variable y'))]
          (lambda y' (substitute body' x replacement)))

        :else
        (lambda y (substitute body x replacement))))))

(defn -main [& _]
  (println "FV(x)          =" (free-vars (variable 'x)))
  (println "FV(λx.x)       =" (free-vars (lambda 'x (variable 'x))))
  (println "FV(λx.x y)     =" (free-vars (lambda 'x (app (variable 'x) (variable 'y)))))
  (println "x[x:=y]        =" (naive-substitute (variable 'x) 'x (variable 'y)))
  (println "(λx.x)[x:=y]   =" (naive-substitute (lambda 'x (variable 'x)) 'x (variable 'y)))
  (println "(λy.x)[x:=y]   =" (naive-substitute (lambda 'y (variable 'x)) 'x (variable 'y))
           " <- захват переменной")
  (println "без захвата:" (substitute (lambda 'y (variable 'x)) 'x (variable 'y)))
  (println "без захвата 2:" (substitute (lambda 'y (lambda 'z (app (app (variable 'x) (variable 'y)) (variable 'z))))
                                        'x (app (variable 'y) (variable 'z)))))
