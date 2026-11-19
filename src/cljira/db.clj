(ns cljira.db
  (:require [clojure.java.jdbc :as jdbc]))

(def db-spec {:dbtype "h2" :dbname "./visits"})

(defn check-visit
  [issue ip]
  (let [results (jdbc/query db-spec
                            ["select preview from visits where ip = ? and key = ?"
                             ip
                             (:key issue)])]
    (if (> (count results) 0)
      (:preview (first results))
      nil)))

(defn update-visit
  [key dt ip]
  (jdbc/execute! db-spec
                 ["merge into visits key(key, ip) values(?, ?, ?)"
                  key
                  ip
                  dt]))

(defn get-dx
  [ip]
  (let [results (jdbc/query db-spec
                            ["select dx from settings where ip = ?"
                             ip])]
    (or (-> (first results) :dx) 1)))

(defn set-dx
  [ip dx]
  (jdbc/execute! db-spec ["merge into settings KEY(ip) values(?, ?)" ip dx]))