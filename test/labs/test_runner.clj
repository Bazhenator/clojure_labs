(ns labs.test-runner
  "Finds every *_test.clj file under test/ and runs it,
   so labs can be added one by one without editing this file."
  (:require [clojure.java.io :as io]
            [clojure.string :as str]
            [clojure.test :as t]))

(defn- file->ns [root file]
  (-> (str (.relativize (.toPath root) (.toPath file)))
      (str/replace #"\.clj$" "")
      (str/replace "_" "-")
      (str/replace #"[/\\]" ".")
      symbol))

(defn test-namespaces []
  (let [root (io/file "test")]
    (->> (file-seq root)
         (filter #(str/ends-with? (.getName %) "_test.clj"))
         (map #(file->ns root %))
         sort)))

(defn -main [& _]
  (let [nss (test-namespaces)]
    (apply require nss)
    (let [{:keys [fail error]} (apply t/run-tests nss)]
      (shutdown-agents)
      (System/exit (if (zero? (+ fail error)) 0 1)))))
