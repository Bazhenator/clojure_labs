(ns booking.search-test
  (:require [clojure.test :refer [deftest is testing]]
            [booking.search :refer [find-route]]
            [booking.routes :as routes]))

(def graph
  {"A" {"B" {:price 50 :tickets 2}
                  "C" {:price 200 :tickets 5}}
             "B" {"C" {:price 50 :tickets 2}
                  "A" {:price 20 :tickets 5}}})

(deftest cheapest-feasible-path
  (testing "A connection may be cheaper than a direct flight"
    (is (= {:path ["A" "B" "C"] :price 100}
           (find-route graph "A" "C" 1))))
  (testing "Exactly enough seats on every leg"
    (is (= {:path ["A" "B" "C"] :price 100}
           (find-route graph "A" "C" 2))))
  (testing "A group cannot be split across paths"
    (is (= {:path ["A" "C"] :price 200}
           (find-route graph "A" "C" 3))))
  (testing "One unavailable leg excludes the whole connecting path"
    (is (= {:path ["A" "C"] :price 200}
           (find-route (assoc-in graph ["B" "C" :tickets] 0)
                       "A" "C" 1))))
  (testing "No feasible path"
    (is (nil? (find-route graph "A" "C" 6)))
    (is (nil? (find-route graph "C" "A" 1)))
    (is (nil? (find-route graph "A" "Z" 1)))))

(deftest relaxation-and-zero-price
  (let [g {"A" {"B" {:price 9 :tickets 2}
                          "C" {:price 1 :tickets 2}}
                     "C" {"B" {:price 0 :tickets 2}}
                     "B" {"D" {:price 1 :tickets 2}
                          "C" {:price 0 :tickets 2}}}]
    (is (= {:path ["A" "C" "B" "D"] :price 2}
           (find-route g "A" "D" 2)))))

(deftest equal-price-paths
  (let [g (assoc-in graph ["A" "C" :price] 100)
        result (find-route g "A" "C" 1)]
    (is (= 100 (:price result)))
    (is (contains? #{["A" "C"] ["A" "B" "C"]} (:path result)))))

(deftest independent-networks
  (let [a (routes/make-network)
        b (routes/make-network)
        ta (get-in a ["City1" "Capital" :tickets])
        tb (get-in b ["City1" "Capital" :tickets])]
    (is (not (identical? ta tb)))
    (is (= 5 @ta @tb))
    (dosync (alter ta dec))
    (is (= 4 @ta))
    (is (= 5 @tb))))

(deftest snapshot-is-immutable
  (let [g (-> routes/empty-map (routes/route "A" "B" 10 3))
        before (routes/snapshot g)]
    (dosync (alter (get-in g ["A" "B" :tickets]) dec))
    (is (= 3 (get-in before ["A" "B" :tickets])))
    (is (= 2 (get-in (routes/snapshot g) ["A" "B" :tickets])))
    (is (= {:path ["A" "B"] :price 10}
           (find-route before "A" "B" 3)))
    (is (nil? (find-route (routes/snapshot g) "A" "B" 3)))))
