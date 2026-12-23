(ns booking.booking-test
  (:require [clojure.test :refer [deftest is]]
            [clojure.test.check.clojure-test :refer [defspec]]
            [clojure.test.check.generators :as gen]
            [clojure.test.check.properties :as prop]
            [booking.core :as core]
            [booking.routes :as routes]
            [booking.passengers :as passengers]))

;; TODO A: add deterministic sequential and concurrent booking tests.
;; TODO B: implement a pure reconciliation predicate for an experiment report.
;; Check request/result correspondence, valid paths, prices, capacities and
;; exact per-edge conservation. Do not check an assumed order of winners.
;; Then add a defspec using the generator below, a fresh graph for each case,
;; run-bookings, and snapshots before/after. Enable it when implemented.

(defn series-gen [graph]
  (gen/bind (gen/choose 1 40)
            (fn [k] (passengers/requests-gen graph k 5))))

;; TODO C: add a property comparing the recorded successful bookings with
;; statistics for both alter and commute, independently for each fresh run.
