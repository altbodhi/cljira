(ns cljira.views
  (:require
   [hiccup.page :as page]
   [ring.util.anti-forgery :as util]
   [cljira.jira :as jira]
   [cljira.db :as db]))

(def title "Jira Summary")

(defn gen-page-head
  [title]
  [:head
   [:title title]])

(defn dt-href-prj [prj]
  [:td [:a {:target "_blank"
            :href (str (:baseUrl cljira.init/cfg) "/projects/" prj "/summary")}
        prj]])

(defn dt [v] (if v (subs v 0 16) ""))

(defn fmt-dt [k e] 
	(let [v (k (:fields  e))]
	(dt v)))

(defn index [dx ip]
  (page/html5
   (gen-page-head title)
   [:h1 title]
   [:h3 ip]
   (when (> (Integer/parseInt dx) 1)
     [:a {:href (str "/" (- (Integer/parseInt dx) 1))} " <<< "])
   [:a {:href (str "/" dx)} (str " ((( " dx " ))) ")]
   [:a {:href (str "/" (+ (Integer/parseInt dx) 1))} " >>> "]
   [:table {:border "all"}
    [:tr [:th "Checked"] [:th "Summary"] [:th "Updated"] [:th "Project"]]
    (for [e (jira/issuesInLast dx ip)]
      [:tr
       [:td (if (= (:preview e) (:updated e)) "OK" "NEW")]
       [:td  [:a {:target (:project-key e)
                  :href (str  "/jump/" (:key e) "/" (:updated e))}
              (:summary e)]]
       [:td (dt (:updated e))]
       (dt-href-prj (:project-key e))])]
   [:hr]
   [:h2 "To Do"]
   [:table {:border "all"} [:tr
                            [:th "#"]
                            [:th "Id"]
                            [:th "Summary"]
                            [:th "Author"]
                            [:th "Created"]
                            [:th "Status"]
                            [:th "Assignee"]
                            [:th "Updated"]
                            [:th "Project"]]
    (for [d (map-indexed (fn [i r] [(+ i 1) r]) (jira/todo))]
      (let [e (second d) ind (first d)]
        [:tr
         [:td [:b (str ind)]]
         [:td (:key e)]
         [:td [:a {:target "_blank" :href (str  "/jump/" (:key e) "/" (:updated (:fields  e)))} (:summary (:fields  e))]]
         [:td (let
               [author (:creator (:fields  e))]
                [:a {:target "_blank" :href (:self author)} (:key author)])]
         [:td (fmt-dt :created e)]
         [:td (:name (:status (:fields  e)))]
         [:td (let
               [assign (:assignee (:fields  e))]
                [:a {:target "_blank" :href (:self assign)} (:key assign)])]
         [:td (fmt-dt :updated e)]
         (dt-href-prj  (:key (:project (:fields e))))]))]))

(defn index-with-settings
  [dx ip]
  (do
    (db/set-dx ip (Integer/parseInt dx))
    (index dx ip)))

(defn jump-to-issue
  [url dt ip]
  (do
    (db/update-visit url  dt ip)
    (page/html5
     [:meta {:http-equiv "refresh"
             :content (str "0;url=" (str  (:baseUrl cljira.init/cfg) "/browse/" url))}])))
