(ns labs.task1-test
  (:require [clojure.test :refer [deftest is testing]]
            [labs.task1 :refer [variable lambda app lambda? free-vars naive-substitute substitute]]))

(deftest free-vars-test
  (is (= #{'x} (free-vars (variable 'x))))
  (is (= #{} (free-vars (lambda 'x (variable 'x)))))
  (is (= #{'y} (free-vars (lambda 'x (app (variable 'x) (variable 'y))))))
  (is (= #{'y 'z} (free-vars (lambda 'x (app (app (variable 'x) (variable 'y)) (variable 'z))))))
  (testing "вопросы из лекции"
    ;; FV(λy.y z) = {z}
    (is (= #{'z} (free-vars (lambda 'y (app (variable 'y) (variable 'z)))))))
  ;; FV(λx.w x (λy.y z)) = {w z}
  (is (= #{'w 'z} (free-vars (lambda 'x (app (app (variable 'w) (variable 'x))
                                             (lambda 'y (app (variable 'y) (variable 'z))))))))
  (testing "затенение: λx. x (λx.x) и свободный x снаружи"
    (is (= #{'x} (free-vars (app (variable 'x) (lambda 'x (variable 'x))))))))

(deftest naive-substitute-test
  (is (= [:var 'y] (naive-substitute (variable 'x) 'x (variable 'y))))
  (is (= [:var 'z] (naive-substitute (variable 'z) 'x (variable 'y))))
  (is (= [:lambda 'x [:var 'x]] (naive-substitute (lambda 'x (variable 'x)) 'x (variable 'y))))
  (is (= [:lambda 'y [:var 'y]] (naive-substitute (lambda 'y (variable 'x)) 'x (variable 'y))))
  (is (= (app (variable 'z) (lambda 'x (variable 'x)))
         (naive-substitute (app (variable 'x) (lambda 'x (variable 'x))) 'x (variable 'z)))))

(deftest substitute-without-capture-test
  (let [result (substitute (lambda 'y (variable 'x)) 'x (variable 'y))]
    (is (lambda? result))
    (is (not= 'y (second result)))
    (is (= #{'y} (free-vars result))))
  (is (= (lambda 'y (variable 'z))
         (substitute (lambda 'y (variable 'x)) 'x (variable 'z)))))
