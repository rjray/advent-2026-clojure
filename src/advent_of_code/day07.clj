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

(defn- ->pair
  "Convert the given line to a [k v] pair"
  [line]
  (let [[_ k v] (re-matches #"([A-Z]+)\s(.*)" line)] [k (parse-content v)]))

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
       (map ->pair)
       (into {})
       find-shovel
       ((partial apply format "%d,%d"))))

(defn- apply-pivots
  "Work through existing pivots, applying them as fitting"
  [pivots row c]
  (reduce (fn [[row c] u]
            (let [k          (row u)
                  row        (dissoc row u)
                  [prest pc] (pivots u)
                  row        (reduce (fn [row [v cv]]
                                       (assoc row v (- (get row v 0)
                                                       (* k cv))))
                                     row prest)
                  c          (mapv #(- %1 (* k %2)) c pc)]
              [row c]))
          [row c] (filter pivots (keys row))))

(defn- derive-initial-row
  "Do the initial derivation of the row from a line of data."
  [pivots args name c]
  (let [row     {name 1}
        [row c] (case (:type args)
                  :at      (list row (mapv args [:y :x]))
                  :from    (let [k (:token args)
                                 l (dec (get row k 0))]
                             (list (assoc row k l) (mapv args [:y :x])))
                  :between (let [k1 (:btw1 args)
                                 l1 (dec (get row k1 0))
                                 k2 (:btw2 args)
                                 l2 (dec (get row k2 0))]
                             (list (merge row {name 2, k1 l1, k2 l2}) c)))
        [row c] (apply-pivots pivots row c)
        row     (into {} (filter (comp not zero? last) row))]
    [row c]))

(defn- process-pivots
  "Process the current content of `pivots` to adjust the equations against `c`"
  [pivots p rest-of-row c]
  (reduce (fn [pivots [q [qrest qc]]]
            ;;(when (qrest "X") (prn "->" q p qrest qc))
            (let [kq    (get qrest p 0)
                  qrest (dissoc qrest p)]
              (if (zero? kq)
                pivots
                (let [qrest (reduce (fn [qr [v cv]]
                                      (assoc qr v (- (get qr v 0) (* kq cv))))
                                    qrest rest-of-row)]
                  (assoc pivots q [qrest
                                   (mapv #(- %1 (* kq %2)) qc c)])))))
          pivots pivots))

(defn- derive-pivots
  "Derive the linear equation for one row, maybe with side-effects on `pivots`"
  [pivots name args]
  (let [[row c] (derive-initial-row pivots args name [0 0])]
    (if (empty? row)
      ;; Empty row doesn't need to be added
      pivots
      ;; Non-empty row needs some additional work
      (let [[p k]       (first row)
            rest-of-row (into {} (map (fn [[u cu]] [u (/ cu k)]) (rest row)))
            c           (mapv #(/ % k) c)
            pivots      (process-pivots pivots p rest-of-row c)]
        (assoc pivots p [rest-of-row c])))))

(defn- ->system-of-le
  "Take the parsed data and make the system of linear equations."
  [pairs]
  (reduce (fn [pivots [k s]] (derive-pivots pivots k s)) {} pairs))

(defn part-2
  "Day 07 Part 2"
  [input]
  (-> input
      u/to-lines
      (->> (map ->pair))
      ->system-of-le
      (get-in ["X" 1])
      (->> (map int))
      ((partial apply format "%d,%d"))))
