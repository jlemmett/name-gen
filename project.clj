(defproject name-gen "0.5.0"
  :description "Finnish version name generator with HTML and JSON endpoints"
  :url "http://github.com/jlemmett/name-gen"
  :license {:name "Eclipse Public License v1.0"
            :url "http://www.eclipse.org/legal/epl-v10.html"}
  :dependencies [[org.clojure/clojure "1.12.8"]
                 [ring/ring-core "1.15.6"]
                 [compojure "1.7.2"]
                 [hiccup "2.0.0"]
                 [ring/ring-defaults "0.7.1"]
                 [cheshire "6.2.1"]
                 [fipp "0.6.26"] ; newer than the fipp pulled in by ring-server, which drags in an old core.rrb-vector that fails to compile on modern JDKs
                 [enlive "1.1.6"]
                 [ring-server "0.5.0"]]
  :uberjar-name "name-gen-standalone.jar"
  :min-lein-version "2.9.0"
  :plugins [[lein-ring "0.12.6"]]
  :ring {:handler name_gen.handler/app
         :init name_gen.handler/init
         :destroy name_gen.handler/destroy}
  :profiles
  {:production
   {:ring
    {:open-browser? false, :stacktraces? false, :auto-reload? false}}
   :dev
   {:dependencies [[ring/ring-mock "0.6.2"]
                   [ring/ring-devel "1.15.6"]]}})