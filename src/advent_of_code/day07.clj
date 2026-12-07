(ns advent-of-code.day07
  (:require [advent-of-code.utils :as u]))

(def ^:private parse-regexps
  [[#"is at (\d+),(\d+)"                    (fn [[_ y x]]
                                              {:type :at
                                               :y (read-string y)
                                               :x (read-string x)})]
   [#"is ([-+]\d+),([-+]\d+) from ([A-Z]+)" (fn [[_ y x t]]
                                              {:type :from,
                                               :token t
                                               :y (read-string y)
                                               :x (read-string x)})]
   [#"is between ([A-Z]+) and ([A-Z]+)"     (fn [[_ a b]]
                                              {:type :between,
                                               :btw1 a
                                               :btw2 b})]])

(defn- parse-content
  "Parse the body-content of the original line"
  [content]
  (loop [[[re func] & rem] parse-regexps]
    (if (nil? re)
      (throw (AssertionError. "Bad string"))
      (let [m (re-matches re content)]
        (if m
          (func m)
          (recur rem))))))

(defn- ->map
  "Convert the lines into a map indexed by their first token"
  [lines]
  (reduce (fn [result line]
            (let [[_ k v] (re-matches #"([A-Z]+)\s(.*)" line)]
              (assoc result k (parse-content v))))
          {} lines))

(defn- between
  "Get the coordinate pair that is between the given two pairs"
  [point-a point-b]
  (mapv #(/ % 2) (mapv + point-a point-b)))

(defn- locate
  "Find the value for the requested token, using `data` and `known`."
  [token data known]
  (if (known token)
    (known token)
    (let [type (data token)]
      (case (:type type)
        :at      (assoc known token [(:y type) (:x type)])
        :from    (let [token2 (:token type)
                       known  (locate token2 data known)]
                   (assoc known token (mapv +
                                            (known token2)
                                            [(:y type) (:x type)])))
        :between (let [token1 (:btw1 type)
                       known  (locate token1 data known)
                       token2 (:btw2 type)
                       known  (locate token2 data known)]
                   (assoc known token
                          (between (known token1) (known token2))))))))

(defn- find-shovel
  "Find the shovel. Recurses through `data` as needed."
  [data]
  (let [known (locate "SHOVEL" data {})]
    (known "SHOVEL")))

(defn part-1
  "Day 07 Part 1"
  [input]
  (->> input
       u/to-lines
       ->map
       find-shovel
       ((partial apply format "%d,%d"))))

(defn- ->matrix
  "Take the parsed data and make the system of linear equations."
  [data]
  )

(defn- find-x
  "Find the 'giant X'. Working backwards from the rules in the data won't do
  it, so try Gaussian Elimination on a system of linear equations."
  [data]
  ())

(defn part-2
  "Day 07 Part 2"
  [input]
  (->> input
       u/to-lines
       ->map
       ->matrix
       find-x
       ((partial apply format "%d,%d"))))
