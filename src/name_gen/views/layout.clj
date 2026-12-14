(ns name_gen.views.layout
  (:require [hiccup.page :refer [html5 include-css]]))

(defn common [& body]
  (html5
   [:head
    [:meta {:charset "utf-8"}]
    [:title "name-gen 0.5.0"]
    (include-css "/css/screen.css")]
   [:body body]))