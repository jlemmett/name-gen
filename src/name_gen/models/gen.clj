(ns name_gen.models.gen)

(defn generate
  ([adjectives nouns]
   [(rand-nth adjectives) (rand-nth nouns)])

  ([adjectives nouns max-len]
   {:pre [(> max-len 6)]}
   (let [name-stream (repeatedly #(generate adjectives nouns))]
     (first (drop-while #(> (+ (count (first %)) (count (second %))) max-len)
                        name-stream)))))

(defn generate-seeded
  "Deterministic name for a seed — same seed always yields the same name.
  Used for the name of the day."
  [adjectives nouns seed]
  (let [rnd (java.util.Random. (long seed))]
    [(nth adjectives (.nextInt rnd (count adjectives)))
     (nth nouns (.nextInt rnd (count nouns)))]))

(defn- by-first-letter [coll]
  (group-by first coll))

(defn generate-alliterative
  "Adjective and noun that start with the same letter."
  ([adjectives nouns]
   (let [adjs (by-first-letter adjectives)
         nouns-by-letter (by-first-letter nouns)
         letters (filter #(and (seq (get adjs %))
                               (seq (get nouns-by-letter %)))
                         (keys adjs))]
     (if (seq letters)
       (let [letter (rand-nth letters)]
         [(rand-nth (get adjs letter))
          (rand-nth (get nouns-by-letter letter))])
       (generate adjectives nouns))))

  ([adjectives nouns max-len]
   {:pre [(> max-len 6)]}
   (let [fits? #(<= (+ (count (first %)) (count (second %))) max-len)]
     (or (first (take 200 (filter fits? (repeatedly #(generate-alliterative adjectives nouns)))))
         (generate adjectives nouns max-len)))))