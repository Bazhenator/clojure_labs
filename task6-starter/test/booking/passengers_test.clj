(ns booking.passengers-test
  (:require [clojure.test :refer [deftest is]]
            [clojure.test.check.clojure-test :refer [defspec]]
            [clojure.test.check.properties :as prop]
            [clojure.test.check.generators :as gen]
            [booking.routes :as routes]
            [booking.passengers :as p]))

(def graph {"A" {"B" {:price 10 :tickets 2}}
            "B" {"C" {:price 20 :tickets 2}}})

(deftest seeded-generation
  (is (= (p/random-passengers graph 20 4 42)
         (p/random-passengers graph 20 4 42)))
  (is (= [] (p/random-passengers graph 0 4 42)))
  (is (= ["A" "B" "C"] (routes/airports graph))))

(defspec generated-requests-are-valid 100
  (prop/for-all [k (gen/choose 0 40)
                 max-group (gen/choose 1 8)
                 seed (gen/choose 0 1000000)]
    (let [requests (p/random-passengers graph k max-group seed)
          cities (set (routes/airports graph))]
      (and (= k (count requests))
           (= k (count (set (map :id requests))))
           (every? (fn [{:keys [from to n]}]
                     (and (cities from) (cities to) (not= from to)
                          (integer? n) (<= 1 n max-group)))
                   requests)))))

(defspec request-series-generator 100
  (prop/for-all [requests (p/requests-gen graph 12 4)]
    (and (= (range 1 13) (map :id requests))
         (every? #(not= (:from %) (:to %)) requests)
         (every? #(<= 1 (:n %) 4) requests))))
