(ns labs.task5
  "Задача 5. (ленивый) параллельный вариант filter с помощью future."
  (:require [clojure.set :as set]))

; 5.1 Parallel filter
(defn parallel-filter [pred coll block-size]
  (let [fs (loop [xs coll acc []]
             (if (empty? xs)
               acc
               (recur (drop block-size xs)
                      (conj acc (future (doall (filter pred (take block-size xs))))))))]
    (doall (mapcat deref fs))))


; 5.2 Lazy Parallel filter
(defn start-block [pred xs n]
  (future (doall (filter pred (take n xs)))))

(defn fill [pred window xs n k]
  (loop [xs xs acc window]
    (if (or (= (count acc) k) (empty? xs))
      [acc xs]
      (recur (drop n xs) (conj acc (start-block pred xs n))))))

(defn step [pred window xs n k]
  (lazy-seq
   (let [[window xs] (fill pred window xs n k)]
     (if (empty? window)
       nil
       (concat (deref (first window))
               (step pred (vec (rest window)) xs n k))))))

(defn lazy-parallel-filter [pred coll block-size]
  (step pred [] coll block-size (.availableProcessors (Runtime/getRuntime))))


;; Demo

(defn slow-even? [x]
  (Thread/sleep 5) ; heavy pred
  (even? x))

(defn -main [& _]
  (println "5.1:" (parallel-filter even? (range 10) 3))
  (println "filter:")
  (time (doall (filter slow-even? (range 400))))
  (println "parallel-filter:")
  (time (doall (parallel-filter slow-even? (range 400) 25)))

  (println "5.2:" (take 10 (lazy-parallel-filter even? (range) 8)))
  (println "filter:")
  (time (doall (take 100 (filter slow-even? (range)))))
  (println "lazy-parallel-filter:")
  (time (doall (take 100 (lazy-parallel-filter slow-even? (range) 25))))

  (shutdown-agents))