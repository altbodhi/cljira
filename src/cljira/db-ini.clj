(ns cljira.db-ini
  (:require [clojure.java.jdbc :as jdbc]
            [clojure.java.io :as io]))

(defn make-db []
  (when (not (.exists (io/as-file "visits.mv.db")))

    (jdbc/with-db-connection [conn {:dbtype "h2" :dbname "./visits"}]
      (jdbc/db-do-commands conn
                           [(jdbc/create-table-ddl :visits
                                                   [[:key "NVARCHAR(255)"]
                                                    [:ip "NVARCHAR (255)"]
                                                    [:preview "NVARCHAR (255)"]])

                            (jdbc/create-table-ddl :settings
                                                   [[:ip "NVARCHAR (255) primary key"]
                                                    [:dx "int"]])]))))

