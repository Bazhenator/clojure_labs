(ns labs.task4
  "Задача 4. Инфиксные выражения: eval (4a) и макрос infix (4b).")

; группировка в префикс операций с высоким приоритетом
(defn group-high [expr]
  (loop [xs (rest expr) acc [(first expr)]]
    (if (empty? xs)
      acc
      (let [op (first xs) y (second xs)]
        (recur (drop 2 xs)
               (if (#{'/ '*} op)
                 (conj (pop acc) (list op (peek acc) y))
                 (conj acc op y)))))))

; группировка в префикс операций с низким приоритетом
(defn group-low [expr]
  ; пары начинаются после 1го эл-та
  (reduce (fn [acc [op y]] (list op acc y)) (first expr) (partition 2 (rest expr))))

; перевод выражения в префикс
(defn infix->prefix [expr]
  (group-low (group-high expr)))

; 4a
(defn eval-expression [expr bindings]
  (let [vars    (remove #{'/ '* '+ '-} (filter symbol? expr))
        missing (remove (fn [s] (contains? bindings s)) vars)]
    (if (empty? missing)
      (let [formula (list 'let (vec (apply concat bindings)) (infix->prefix expr))]
        (eval formula))   ; запуск 
      (throw (ex-info (str "Нет значений для " (vec missing)) {:vars missing})))))
; 4b 
(defmacro infix [expr]
  (infix->prefix expr))

(defn -main [& _]
  (println "4a:" (eval-expression '(1 + 4 * 3 - 5 / 2) {}))
  (println "4a:" (eval-expression '(x + 4 * y - 5 / 2) '{x 10, y 4}))
  (println "4a:" (eval-expression '(x - y - 2) '{x 10, y 3}))
  (println "4a:" (eval-expression '(x / y * 2) '{x 8, y 4}))
  (try
    (eval-expression '(x + z) '{x 1})
    (catch Exception e
      (println "4a, ошибка:" (ex-message e))))

  #_:clj-kondo/ignore
  (println "4b:" (infix (2 + 3 * 4)))
  #_:clj-kondo/ignore
  (println "4b:" (infix (10 - 3 - 2)))
  #_:clj-kondo/ignore
  (println "4b:" (let [x 8 y 4] (infix (x / y * 2))))
  (println "macroexpand-1:"
           (macroexpand-1 '(labs.task4/infix (x + 4 * y - 5 / 2)))))