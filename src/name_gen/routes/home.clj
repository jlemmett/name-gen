(ns name_gen.routes.home
  (:require [compojure.core :refer [defroutes GET]]
            [name_gen.views.layout :as layout]
            [name_gen.models.gen :as gen]
            [name_gen.models.photo :as photo]
            [name_gen.models.stats :as stats]
            [name_gen.data.data :as data]))

(defn as-link [[adjective noun]]
  [:h1
   [:a {:href (str "http://fi.wiktionary.org/wiki/" adjective) :target "_blank"} adjective]
   "&nbsp;"
   [:a {:href (str "http://fi.wikipedia.org/wiki/" noun) :target "_blank"} noun]])

(defn photo-tag
  "An <img> for the noun's Wikipedia thumbnail, if we could fetch one."
  [noun]
  (when-let [url (photo/photo-for noun)]
    [:div {:class "animal-photo"}
     [:img {:src url :alt noun}]]))

(defn home
  ([] (home -1))
  ([max-len]
   (let [name (if (> max-len 6)
                (gen/generate data/adjectives-fi data/animals-fi max-len)
                (gen/generate data/adjectives-fi data/animals-fi))]
     (stats/record! name)
     (layout/common
      (list
       (as-link name)
       (photo-tag (second name))
       [:p {:class "daily-name"}
        "Name of the day: "
        (let [daily (gen/generate-seeded data/adjectives-fi data/animals-fi
                                         (int (/ (System/currentTimeMillis) 86400000)))]
          (list
           [:a {:href (str "http://fi.wiktionary.org/wiki/" (first daily)) :target "_blank"} (first daily)]
           [:a {:href (str "http://fi.wikipedia.org/wiki/" (second daily)) :target "_blank"} (second daily)]))]
       [:br] [:br] [:br]
       [:h5 [:a {:href "http://github.com/jlemmett/name-gen"
                 :target "_blank"} "GitHub"]]
       [:h5 [:a {:href "http://twitter.com/jlemm"
                 :target "_blank"} "@jlemm"]])))))

(defroutes home-routes
  (GET "/" [] (home))
  (GET "/:max-len" [max-len] (home (Integer/parseInt max-len))))