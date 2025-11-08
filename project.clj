(defproject name-gen "0.3.0"
  :description "version name generator 0.3.1 'rela ilves'"
  :url "http://example.com/FIXME"
  :dependencies [[org.clojure/clojure "1.12.3"]
                 [compojure "1.7.2"]
                 [hiccup "2.0.0"]
                 [ring-server "0.5.0"]
                 [ring/ring-defaults "0.7.0"]
                 [enlive "1.1.6"]]
  :uberjar-name "name-gen-standalone.jar"
  :min-lein-version "2.0.0"
  :plugins [[lein-ring "0.12.6"]]
  :ring {:handler name-gen.handler/app
         :init name-gen.handler/init
         :destroy name-gen.handler/destroy}
  :aot :all
  :profiles
  {:production
   {:ring
    {:open-browser? false, :stacktraces? false, :auto-reload? false}}
   :dev
   {:dependencies [[ring/ring-mock "0.6.2"] [ring/ring-devel "1.15.3"]]}})
