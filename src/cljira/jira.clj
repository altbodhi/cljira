(ns cljira.jira
  (:require [clj-http.client :as client]
            [clojure.data.json :as json]
            [cljira.init :as init]
            [cljira.db :as db]))

(def baseUrl (:baseUrl init/cfg))

(def usr (:usr init/cfg))

(def pwd (:pwd init/cfg))

(defn getJson [dx]
  (let [url
        (str baseUrl "/rest/api/2/search?jql=updated++>=++\"-" dx "d\"")]
    (client/get url
                {:basic-auth [usr pwd]
                 :accept :json})))


  ;;[{:fields {:summary url}}]))

(defn issues [js]
  (:issues
   (json/read-str js :key-fn keyword)))

(defn issue [e]
  (let [fields  (:fields e)]
    {:id (:id e)
     :key (:key e)
     :updated (:updated fields)
     :project-key (:key (:project fields))
     :summary (:summary fields)}))

(defn issuesInLast
  [dx ip]
  (map (fn [e]  (update e :preview (fn [x] (db/check-visit e ip))))
       (map issue
            (issues
             (:body (getJson dx))))))

(defn todo []
;;(comment
  (let [url
        (str baseUrl "/rest/api/2/search?jql=status in (\"In Progress\", \"To Do\") ORDER BY updated DESC")
        resp (client/get url
                         {:basic-auth [usr pwd]
                          :accept :json})]
    (issues (:body resp))))
