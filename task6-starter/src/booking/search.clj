(ns booking.search)

(defn- cheapest-entry [frontier]
  (apply min-key (comp :price val) frontier))

(defn- relax-edge [frontier visited n best dest {:keys [price tickets]}]
  (let [cost (+ (:price best) price)
        previous (get frontier dest)]
    (if (and (>= tickets n)
             (not (contains? visited dest))
             (or (nil? previous) (< cost (:price previous))))
      (assoc frontier dest {:path (conj (:path best) dest)
                            :price cost})
      frontier)))

(defn- expand [graph frontier visited n city best]
  (reduce-kv (fn [queue dest edge]
               (relax-edge queue visited n best dest edge))
             (dissoc frontier city)
             (get graph city {})))

(defn find-route
  "Dijkstra on a numeric snapshot; returns a path including both endpoints
   and its price per passenger, or nil. All prices must be nonnegative."
  [graph from to n]
  {:pre [(integer? n) (pos? n) (not= from to)]}
  (loop [frontier {from {:path [from] :price 0}}
         visited #{}]
    (when (seq frontier)
      (let [[city best] (cheapest-entry frontier)]
        (if (= city to)
          best
          (let [visited (conj visited city)]
            (recur (expand graph frontier visited n city best)
                   visited)))))))
