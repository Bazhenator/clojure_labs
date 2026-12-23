(ns booking.passengers
  (:require [booking.routes :as routes]
            [clojure.test.check.generators :as gen]))

(defn requests-gen
  "Generator of a vector of k requests, with unique IDs within the series."
  [graph k max-group]
  {:pre [(integer? k) (not (neg? k))
         (integer? max-group) (pos? max-group)]}
  (let [cities (routes/airports graph)
        m (count cities)]
    (->> (gen/tuple (gen/choose 0 (dec m))
                    (gen/choose 1 (dec m))
                    (gen/choose 1 max-group))
         (#(gen/vector % k))
         (gen/fmap (fn [samples]
                     (mapv (fn [id [i offset n]]
                             {:id id :from (cities i)
                              :to (cities (mod (+ i offset) m)) :n n})
                           (range 1 (inc k)) samples))))))

(defn random-passengers
  "Generate k requests. The same seed and graph topology give the same data."
  ([graph k max-group]
   (gen/generate (requests-gen graph k max-group)))
  ([graph k max-group seed]
   (gen/generate (requests-gen graph k max-group) 30 seed)))
