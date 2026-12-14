(ns advent-of-code.day06
  (:require [advent-of-code.utils :as u]
            [clojure.string :as str]))

(defn- connect
  "Add connections to `graph` between `n` and every element in `es`"
  [graph n es]
  (reduce (fn [graph' e]
            (update (update graph' n (fnil conj #{}) e) e (fnil conj #{}) n))
          graph es))

(defn- ->graph
  "Convert the input lines into a graph representation"
  [lines]
  (reduce (fn [graph line]
            (let [[_ n es] (re-matches #"(\d+)-(\d+(?:,\d+)*)" line)
                  n        (read-string n)
                  es       (map read-string (str/split es #","))]
              (connect graph n es)))
          {} lines))

(defn- get-next
  "Get the next layer value, updating `seen` and `degree` in the process"
  [graph layer degree seen]
  (loop [[n & ns] layer, nlayer [], degree degree, seen seen]
    (if (nil? n)
      (list nlayer degree seen)
      (let [state (reduce (fn [st m]
                            (let [deg  (update (st 1) m dec)
                                  bool (and (nil? ((st 2) m))
                                            (< (deg m) 4))
                                  sen  (if bool (conj (st 2) m) (st 2))
                                  lay  (if bool (conj (st 0) m) (st 0))]
                              [lay deg sen]))
                          [nlayer degree seen]
                          (graph n))]
        (recur ns (state 0) (state 1) (state 2))))))

(defn- find-center
  "Find the mid-point of the grid that `graph` describes"
  [graph]
  (let [degree (reduce (fn [acc [n edges]]
                         (assoc acc n (count edges)))
                       {} graph)
        layer  (filter #(< (degree %) 4) (keys graph))
        seen   (set layer)]
    (loop [layer layer, degree degree, seen seen]
      (if (> (count layer) 1)
        (let [[n-layer n-degree n-seen] (get-next graph layer degree seen)]
          (recur n-layer n-degree n-seen))
        (first layer)))))

(defn part-1
  "Day 06 Part 1"
  [input]
  (->> input
       u/to-lines
       ->graph
       find-center))

(defn- simple-bfs
  "Simple breadth-first search to get distances from given node to others"
  [graph start]
  (let [queue (u/pqueue [start])]
    (loop [queue queue, dist {start 0}]
      (let [value (peek queue), queue (pop queue)]
        (if (nil? value)
          dist
          (let [next-dist (inc (dist value))
                edges     (filter #(not (contains? dist %)) (graph value))]
            (recur (into queue edges) (reduce (fn [d n]
                                                (assoc d n next-dist))
                                              dist edges))))))))

(defn- cached-dist
  "Get the cached distance from `src` to `dst` across grid. Use `cache` if
  possible. If it isn't in the cache, add it."
  [src dst cache grid]
  (let [cache (if (contains? cache src)
                cache
                (assoc cache src (simple-bfs grid src)))]
    [(get-in cache [src dst]) cache]))

(defn- find-top-corner
  "Locate the coordinates of the specified (left or right) corner. Return the
  coordinate pair and the updated distances cache. "
  [which grid corners anchors cache]
  (let [[op1 op2] (if (= which :left) [+ -] [- +])]
    (loop [[corner & corners] corners, cache cache]
      (if (nil? corner)
        [corner cache]
        (let [[results cache] (reduce (fn [[res-set cache] [target [y x]]]
                                        (let [[d c] (cached-dist corner
                                                                 target
                                                                 cache
                                                                 grid)
                                              res   (op2 (op1 x y) d)]
                                          [(conj res-set res) c]))
                                      [#{} cache] anchors)]
          (if (= 1 (count results))
            [corner cache]
            (recur corners cache)))))))

(defn- find-node
  "Locate the specific node on the grid described by `graph` and return coords"
  [grid node anchors]
  (let [cache               {}
        corners             (map first (filter (fn [[_ ed]] (= 2 (count ed)))
                                               grid))
        [top-lt cache]      (find-top-corner :left grid corners anchors cache)
        [top-rt cache]      (find-top-corner :right grid corners anchors cache)
        [a1-y a1-x]         (anchors 1)
        [tls-dist cache]    (cached-dist top-lt 1 cache grid)
        [tlr-dist cache]    (cached-dist top-rt 1 cache grid)
        tl-sum              (- (+ a1-x a1-y) tls-dist)
        tr-diff             (+ (- a1-x a1-y) tlr-dist)
        [corner-span cache] (cached-dist top-lt top-rt cache grid)
        tl-x                (int (/ (- (+ tl-sum tr-diff) corner-span) 2))
        tl-y                (- tl-sum tl-x)
        tr-y                tl-y
        tr-x                (+ tl-x corner-span)
        [tl-dist cache]     (cached-dist top-lt node cache grid)
        [tr-dist]           (cached-dist top-rt node cache grid)
        y                   (int (/ (+ tl-dist tl-x tl-y
                                       (- tr-x) tr-y tr-dist) 2))
        x                   (+ (- tr-x tr-y tr-dist) y)]
    [y x]))

(defn part-2
  "Day 06 Part 2"
  [input]
  (-> input
      u/to-lines
      ->graph
      (find-node 2026 {1 [47 30], 2 [29 59], 3 [56 35]})
      ((partial apply format "%d,%d"))))
