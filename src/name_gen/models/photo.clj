(ns name_gen.models.photo
  (:require [cheshire.core :as json])
  (:import [java.net.http HttpClient HttpRequest HttpResponse HttpResponse$BodyHandlers]
           [java.net URI URLEncoder]
           [java.time Duration]))

(def ^:private client
  (-> (HttpClient/newBuilder)
      (.connectTimeout (Duration/ofSeconds 2))
      .build))

(def ^:private cache (atom {}))

(def ^:const summary-url-base
  "https://fi.wikipedia.org/api/rest_v1/page/summary/")

(def ^:const user-agent
  ;; Wikimedia blocks requests without a descriptive User-Agent (403)
  "name-gen/0.5.0 (Finnish version name generator; https://github.com/jlemmett/name-gen)")

(defn- encode-path-segment [s]
  (-> (URLEncoder/encode s "UTF-8") (.replace "+" "%20")))

(defn- fetch-photo-url [word]
  (try
    (let [uri (URI. (str summary-url-base (encode-path-segment word)))
          request (-> (HttpRequest/newBuilder uri)
                      (.header "User-Agent" user-agent)
                      (.timeout (Duration/ofSeconds 3))
                      (.GET)
                      (.build))
          response (.send client request
                          (HttpResponse$BodyHandlers/ofString))]
      (when (= 200 (.statusCode response))
        (get-in (json/parse-string (.body response) true) [:thumbnail :source])))
    (catch Exception _
      nil)))

(defn photo-for
  "Best-effort thumbnail URL for a word's Finnish Wikipedia page.
  Returns nil when the page or image does not exist; results are cached."
  [word]
  (if (contains? @cache word)
    (get @cache word)
    (let [url (fetch-photo-url word)]
      (swap! cache assoc word url)
      url)))