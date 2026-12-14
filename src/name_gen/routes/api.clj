(ns name_gen.routes.api
  (:require [cheshire.core :as json]
            [compojure.core :refer [defroutes GET]]
            [ring.util.response :as response]
            [name_gen.models.gen :as gen]
            [name_gen.models.photo :as photo]
            [name_gen.models.stats :as stats]
            [name_gen.data.data :as data]))

(def ^:const min-len 7)

(defn- epoch-day []
  (int (/ (System/currentTimeMillis) 86400000)))

(defn- daily-name []
  (gen/generate-seeded data/adjectives-fi data/animals-fi (epoch-day)))

(defn- wiktionary-url [word]
  (str "http://fi.wiktionary.org/wiki/" word))

(defn- wikipedia-url [word]
  (str "http://fi.wikipedia.org/wiki/" word))

(defn- name-body [name]
  (stats/record! name)
  (let [[adjective noun] name
        photo (photo/photo-for noun)]
    {:adjective adjective
     :noun noun
     :length (+ (count adjective) (count noun))
     :photo photo
     :links {:adjective (wiktionary-url adjective)
             :noun (wikipedia-url noun)}}))

(defn- json-response
  ([body] (json-response body 200))
  ([body status]
   (-> (response/response (json/generate-string body))
       (response/status status)
       (response/content-type "application/json; charset=utf-8"))))

(defn- max-len-response
  "Parse and validate a :max-len path parameter, generating with gen-fn."
  [max-len gen-fn]
  (try
    (let [n (Integer/parseInt max-len)]
      (if (> n min-len)
        (json-response (name-body (gen-fn data/adjectives-fi data/animals-fi n)))
        (json-response {:error (str "max-len must be greater than " min-len)} 400)))
    (catch NumberFormatException _
      (json-response {:error "max-len must be an integer"} 400))))

(defroutes api-routes
  (GET "/api/health" []
    (json-response {:status "ok"}))

  (GET "/api/stats" []
    (json-response (stats/stats)))

  (GET "/api/name-of-the-day" []
    (json-response (name-body (daily-name))))

  (GET "/api/name" []
    (json-response (name-body (gen/generate data/adjectives-fi data/animals-fi))))

  (GET "/api/name/alliterate" []
    (json-response (name-body (gen/generate-alliterative data/adjectives-fi data/animals-fi))))

  (GET "/api/name/alliterate/:max-len" [max-len]
    (max-len-response max-len gen/generate-alliterative))

  (GET "/api/name/:max-len" [max-len]
    (max-len-response max-len gen/generate)))