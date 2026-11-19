(ns cljira.handler
  (:require [compojure.core :refer :all]
            [compojure.route :as route]
            [ring.middleware.defaults :refer [wrap-defaults site-defaults]]
            [org.httpkit.server :as ohs]
            [cljira.views :as views]))

(defroutes app-routes
  (GET "/"
    request
    (let [ip (:remote-addr request)]
      (views/index-with-settings (str (cljira.db/get-dx ip)) ip)))
  (GET "/:dx"
    [dx :as request]
    (views/index-with-settings (-> request :params :dx) (:remote-addr request)))
  (GET "/jump/:url/:dt"
    [url :as request dt]  (views/jump-to-issue url dt (:remote-addr request)))
  (route/not-found "Not Found"))

(def app
  (wrap-defaults app-routes site-defaults))

(defn -main
  [& [port]]
  (let [portNum (Integer. (or port 5000))]
    (ohs/run-server app-routes {:port  portNum
                                :join? false})))