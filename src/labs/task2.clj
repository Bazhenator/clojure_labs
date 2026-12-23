(ns labs.task2
  "Задача 2. Генерация строк (хвостовая рекурсия и функции высшего порядка)
  и вычисление арифметического выражения через S-выражение и eval.")

;; ---------------------------------------------------------------
;; 2a. Хвостовая рекурсия: только loop/recur, first/rest/cons/empty?
;; Обходим «дерево» префиксов в глубину с явным стеком.
;; ---------------------------------------------------------------

(defn- last-char
  "Последний символ строки или nil для пустой строки."
  [s]
  (when (pos? (count s))
    (nth s (dec (count s)))))

(defn- push-extensions
  "Кладёт в стек все продолжения prefix на один символ из chars,
  у которых новый символ не совпадает с последним символом prefix."
  [prefix chars stack]
  (let [prev (last-char prefix)]
    (loop [cs    chars
           stack stack]
      (if (empty? cs)
        stack
        (let [c (first cs)]
          (recur (rest cs)
                 (if (= c prev)
                   stack
                   (cons (str prefix c) stack))))))))

(defn generate-strings [chars n]
  (loop [stack  (list "")
         result '()]
    (if (empty? stack)
      result
      (let [s (first stack)]
        (if (= (count s) n)
          (recur (rest stack) (cons s result))
          (recur (push-extensions s chars (rest stack)) result))))))

;; ---------------------------------------------------------------
;; 2b. То же самое через функции высшего порядка (без loop и рекурсии).
;; n раз «наращиваем» все строки на один символ.
;; ---------------------------------------------------------------

(defn- extend-all [strings chars]
  (mapcat (fn [s]
            (map #(str s %)
                 (remove #(= % (last s)) chars)))
          strings))

(defn generate-strings-fp [chars n]
  (reduce (fn [strings _] (extend-all strings chars))
          '("")
          (range n)))

;; ---------------------------------------------------------------
;; 2c. Инфиксное выражение -> S-выражение -> eval.
;; Шаг 1: сворачиваем * и / (высокий приоритет) слева направо.
;; Шаг 2: сворачиваем + и - слева направо.
;; Сами операции НЕ вычисляем — только строим форму.
;; ---------------------------------------------------------------

(def ^:private high-priority #{'* '/})
(def ^:private allowed-ops   #{'+ '- '* '/})

(declare ->s-expr)

(defn- operand
  "Число или вложенное выражение в скобках"
  [x]
  (if (sequential? x) (->s-expr x) x))

(defn- check-op [op]
  (when-not (contains? allowed-ops op)
    (throw (ex-info (str "Недопустимый оператор: " op) {:op op})))
  op)

(defn- fold-left
  "(a op1 b op2 c) -> (op2 (op1 a b) c): левоассоциативная свёртка."
  [first-operand op-operand-pairs]
  (reduce (fn [acc [op x]] (list op acc x))
          first-operand
          op-operand-pairs))

(defn- group-high-priority
  "Склеивает операнды, связанные * и /, в подформы.
  (1 + 4 * 3 - 5 / 2) -> [1 [+ (* 4 3)] [- (/ 5 2)]]"
  [[x & more]]
  (reduce (fn [[head pairs] [op y]]
            (let [op (check-op op)
                  y  (operand y)]
              (cond
                (not (contains? high-priority op))
                [head (conj pairs [op y])]

                (empty? pairs)
                [(list op head y) pairs]

                :else
                (let [[prev-op prev-y] (peek pairs)]
                  [head (conj (pop pairs) [prev-op (list op prev-y y)])]))))
          [(operand x) []]
          (partition 2 more)))

(defn ->s-expr
  "Преобразует инфиксный список в форму Clojure."
  [expr]
  (when (or (empty? expr) (even? (count expr)))
    (throw (ex-info "Ожидается: число оператор число ... число" {:expr expr})))
  (let [[head pairs] (group-high-priority expr)]
    (fold-left head pairs)))

(defn eval-expression [expr]
  (eval (->s-expr expr)))

(defn -main [& _]
  (println "2a:" (generate-strings [\a \b \c] 1))
  (println "2a:" (generate-strings [\a \b \c] 2))
  (println "2a:" (generate-strings [\a \b \c] 3))
  (println "2a, n=0:" (pr-str (generate-strings [\a \b] 0)))
  (println "2b:" (generate-strings-fp [\a \b \c] 1))
  (println "2b:" (generate-strings-fp [\a \b \c] 2))
  (println "2b:" (generate-strings-fp [\a \b \c] 3))
  (doseq [e ['(1 + 4 * 3 - 5 / 2) '(2 + 3 * 4) '(10 - 3 - 2) '(8 / 4 * 2)]]
    (println "2c:" e "->" (->s-expr e) "=>" (eval-expression e))))
