(ns name_gen.handler
  (:require [compojure.core :refer [defroutes routes]]
            [compojure.route :as route]
            [ring.middleware.defaults :refer [wrap-defaults site-defaults]]
            [ring.middleware.resource :refer [wrap-resource]]
            [ring.middleware.file-info :refer [wrap-file-info]]
            [name_gen.routes.home :refer [home-routes]]
            [name_gen.routes.api :refer [api-routes]]))

(defn init []
  (println "name-gen is starting"))

(defn destroy []
  (println "name-gen is shutting down"))

(defroutes app-routes
  (route/not-found "Not Found"))

(def app
  (-> (routes api-routes home-routes app-routes)
      (wrap-defaults (assoc-in site-defaults [:response :body-splicing] false))
      (wrap-resource "public")
      (wrap-file-info)))