(ns name_gen.test.handler
  (:require [clojure.test :refer :all]
            [ring.mock.request :as mock]
            [cheshire.core :as json]
            [name_gen.handler :refer [app]]))

(deftest home-page
  (testing "main route"
    (let [response (app (mock/request :get "/"))]
      (is (= (:status response) 200))
      (is (re-find #"<title>name-gen" (:body response)))))

  (testing "max-len route"
    (let [response (app (mock/request :get "/12"))]
      (is (= (:status response) 200))))

  (testing "not-found route"
    (let [response (app (mock/request :get "/invalid/path/here"))]
      (is (= (:status response) 404)))))

(deftest api-page
  (testing "health endpoint"
    (let [response (app (mock/request :get "/api/health"))
          body (json/parse-string (:body response) true)]
      (is (= (:status response) 200))
      (is (= (:status body) "ok"))))

  (testing "name endpoint returns valid JSON"
    (let [response (app (mock/request :get "/api/name"))
          body (json/parse-string (:body response) true)]
      (is (= (:status response) 200))
      (is (string? (:adjective body)))
      (is (string? (:noun body)))
      (is (= (+ (count (:adjective body)) (count (:noun body)))
             (:length body)))))

  (testing "name endpoint respects max-len"
    (let [response (app (mock/request :get "/api/name/15"))
          body (json/parse-string (:body response) true)]
      (is (= (:status response) 200))
      (is (<= (:length body) 15))))

  (testing "name of the day is deterministic"
    (let [first-call (json/parse-string (:body (app (mock/request :get "/api/name-of-the-day"))) true)
          second-call (json/parse-string (:body (app (mock/request :get "/api/name-of-the-day"))) true)]
      (is (= (:status (app (mock/request :get "/api/name-of-the-day"))) 200))
      (is (= (:adjective first-call) (:adjective second-call)))
      (is (= (:noun first-call) (:noun second-call)))))

  (testing "alliterate endpoint"
    (let [response (app (mock/request :get "/api/name/alliterate"))
          body (json/parse-string (:body response) true)]
      (is (= (:status response) 200))
      (is (= (first (:adjective body)) (first (:noun body)))))
    (let [response (app (mock/request :get "/api/name/alliterate/20"))
          body (json/parse-string (:body response) true)]
      (is (= (:status response) 200))
      (is (<= (:length body) 20))
      (is (= (first (:adjective body)) (first (:noun body))))))

  (testing "stats endpoint"
    (let [before (:generated (json/parse-string (:body (app (mock/request :get "/api/stats"))) true))
          response (app (mock/request :get "/api/name"))
          after (:generated (json/parse-string (:body (app (mock/request :get "/api/stats"))) true))]
      (is (= (:status response) 200))
      (is (= after (inc before)))))

  (testing "rejects invalid max-len"
    (let [too-short (app (mock/request :get "/api/name/3"))
          not-numeric (app (mock/request :get "/api/name/abc"))]
      (is (= (:status too-short) 400))
      (is (= (:status not-numeric) 400)))))