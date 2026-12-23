(ns booking.core
  (:require [booking.routes :as routes]
            [booking.search :as search]
            [booking.passengers :as passengers]))

(defn book-tickets [graph {:keys [id from to n] :as request}]
  ;; TODO A: inside dosync, take a snapshot, find the cheapest feasible path,
  ;; decrement all its ticket refs and return a success or failure record.
  ;; TODO B: measure transaction attempts with an external diagnostic atom.
  ;; TODO C: update shared statistics in the same transaction on success.
  (throw (ex-info "Not implemented" {:request request})))

(defn run-bookings
  "Returns an immutable ledger (one result per request, in input order)."
  [graph requests]
  (let [jobs (mapv (fn [request]
                     (future (book-tickets graph request)))
                   requests)]
    (mapv deref jobs)))

(defn run [k max-group seed]
  (let [graph (routes/make-network)
        requests (passengers/random-passengers graph k max-group seed)
        before (routes/snapshot graph)
        results (run-bookings graph requests)]
    {:requests requests :before before :results results
     :after (routes/snapshot graph)}))
