(ns name_gen.util.util
  (:require [net.cgrand.enlive-html :as html]))

(defn fetch-url [url]
  (html/html-resource (java.net.URL. url)))

(defn filter-plurals-and-suffixes [s]
  (not (or (.endsWith s "t") (.startsWith s "-"))))

(defn fetch-to-list [url selector]
  (map html/text (html/select (fetch-url url) selector)))

(defn fetch-to-vector
  ([url selector]
   (vec (fetch-to-list url selector)))
  ([url selector filter-pred]
   (vec (filter filter-pred (fetch-to-list url selector)))))

(defn gen-numbers [start end step]
  (take-while #(<= % end) (iterate #(+ % step) start)))

(defn gen-sanakirja-urls []
  (let [base-url "http://www.sanakirja.org/cat.php?id=4&l=17&start="
        start-parameters (gen-numbers 100 8200 100)]
    (map #(str base-url %) start-parameters)))

(defn get-sanakirjaorg-words [url]
  (fetch-to-list url [:.category :li]))

(defn get-sanakirjaorg-words-test [_]
  '(url url))

(defn get-all-sanakirjaorg-words [urls]
  (reduce (fn [all-words url] (concat all-words (get-sanakirjaorg-words url)))
          [] urls))

;; http://www.sanakirja.org/cat.php?id=4&l=17&start=100
;; ..
;; http://www.sanakirja.org/cat.php?id=4&l=17&start=8200

;; TODO: Fetch all of the above programatically