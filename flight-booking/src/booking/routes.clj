(ns booking.routes)

(def empty-map {})

(defn route
  "Adds a directed flight; price is per passenger. One ref per flight."
  [route-map from to price tickets-num]
  {:pre [(string? from) (string? to) (not= from to)
         (integer? price) (not (neg? price))
         (integer? tickets-num) (not (neg? tickets-num))
         (not (contains? (get-in route-map [from]) to))]}
  (assoc-in route-map [from to]
            {:price price
             :tickets (ref tickets-num
                           :validator #(and (integer? %) (>= % 0)))}))

(defn make-network []
  (-> empty-map
      (route "City1" "Capital" 200 5)
      (route "Capital" "City1" 250 5)
      (route "City2" "Capital" 200 5)
      (route "Capital" "City2" 250 5)
      (route "City3" "Capital" 300 3)
      (route "Capital" "City3" 400 3)
      (route "City1" "Town1_X" 50 2)
      (route "Town1_X" "City1" 150 2)
      (route "Town1_X" "TownX_2" 50 2)
      (route "TownX_2" "Town1_X" 150 2)
      (route "TownX_2" "City2" 50 3)
      (route "City2" "TownX_2" 150 3)
      (route "City2" "Town2_3" 50 2)
      (route "Town2_3" "City2" 150 2)
      (route "Town2_3" "City3" 50 3)
      (route "City3" "Town2_3" 150 2)))

(defn airports [graph]
  (->> (concat (keys graph) (mapcat keys (vals graph)))
       distinct sort vec))

(defn snapshot
  "Numeric immutable snapshot. Nested dosync joins the booking transaction."
  [graph]
  (dosync
    (into {} (for [[from outgoing] graph]
               [from (into {} (for [[to edge] outgoing]
                                [to (update edge :tickets deref)]))]))))
