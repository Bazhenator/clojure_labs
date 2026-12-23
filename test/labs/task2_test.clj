(ns labs.task2-test
  (:require [clojure.test :refer [deftest is testing]]
            [labs.task2 :refer [generate-strings generate-strings-fp ->s-expr eval-expression]]))

(def expected-abc-2 #{"ab" "ac" "ba" "bc" "ca" "cb"})

(defn- no-adjacent-equal? [s]
  (every? (fn [[a b]] (not= a b)) (partition 2 1 s)))

(deftest generate-strings-test
  (doseq [gen [generate-strings generate-strings-fp]]
    (testing (str gen)
      (is (= expected-abc-2 (set (gen [\a \b \c] 2))))
      (is (= 6 (count (gen [\a \b \c] 2))))
      (is (= '("") (gen [\a \b] 0)))
      (is (= #{"a" "b"} (set (gen [\a \b] 1))))
      (is (= #{"aba" "bab"} (set (gen [\a \b] 3))))
      (is (empty? (gen [] 2)))
      ;; 3 * 2^(n-1) строк, все без повторов соседей
      (let [r (gen [\a \b \c] 6)]
        (is (= 96 (count r) (count (set r))))
        (is (every? no-adjacent-equal? r))))))

(deftest tail-recursion-handles-big-input
  (is (= (* 4 (long (Math/pow 3 9))) (count (generate-strings [\a \b \c \d] 10)))))

(deftest eval-expression-test
  (is (= '(- (+ 1 (* 4 3)) (/ 5 2)) (->s-expr '(1 + 4 * 3 - 5 / 2))))
  (is (= 21/2 (eval-expression '(1 + 4 * 3 - 5 / 2))))
  (is (= 14 (eval-expression '(2 + 3 * 4))))
  (is (= 5 (eval-expression '(10 - 3 - 2))))
  (is (= 4 (eval-expression '(8 / 4 * 2))))
  (is (= 7 (eval-expression '(7))))
  (is (= 1 (eval-expression '(2 * 3 - 10 / 2))))
  (is (= 20 (eval-expression '((2 + 3) * 4))))
  (is (thrown? clojure.lang.ExceptionInfo (eval-expression '(1 % 2)))))
