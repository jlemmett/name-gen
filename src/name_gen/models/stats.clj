(ns name_gen.models.stats)

(def ^:private store (atom {:generated 0 :longest nil}))

(defn- name-summary [[adjective noun]]
  {:adjective adjective
   :noun noun
   :length (+ (count adjective) (count noun))})

(defn record!
  "Count a generated name and remember the longest one so far."
  [name]
  (let [summary (name-summary name)
        stats (swap! store
                     (fn [{:keys [generated longest]}]
                       {:generated (inc generated)
                        :longest (if (or (nil? longest)
                                         (> (:length summary) (:length longest)))
                                   summary
                                   longest)}))]
    stats))

(defn stats []
  @store)