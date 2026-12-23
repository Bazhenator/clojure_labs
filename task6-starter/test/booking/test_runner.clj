(ns booking.test-runner
  (:require [clojure.test :as t]
            [booking.search-test]
            [booking.passengers-test]
            [booking.booking-test]))

(defn -main [& _]
  (let [{:keys [fail error]} (t/run-tests 'booking.search-test
                                         'booking.passengers-test
                                         'booking.booking-test)]
    (shutdown-agents)
    (System/exit (if (zero? (+ fail error)) 0 1))))
