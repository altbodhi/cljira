(ns cljira.init
  (:require
   [clojure.java.io :as io]
   [clojure.data.json :as json]))

(defn read-config [filename]
  (if (.exists (io/file filename))
    (let [s (slurp filename)]
      (json/read-str s :key-fn keyword))))

(def cfg (or (read-config "config.json")
             {:baseUrl "https://jira.company-it.local:8080"
              :pwd "password"
              :usr "username"}))
