(ns advent-of-code.day06
  (:require [advent-of-code.utils :as u]
            [clojure.string :as str]))

(defn- connect
  "Add connections to `graph` between `n` and every element in `es`"
  [graph n es]
  (reduce (fn [graph' e]
            (update (update graph' n (fnil conj #{})e ) e (fnil conj #{}) n))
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
  (let [queue (into clojure.lang.PersistentQueue/EMPTY [start])]
    (loop [queue queue, dist {start 0}]
      (let [value (peek queue), queue (pop queue)]
        (if (nil? value)
          dist
          (let [edges (filter #(not (contains? dist %)) (graph value))
                [d q] (reduce (fn [[d q] n]
                                [(conj d (inc (d value))) (into q (list n))])
                              [dist queue] edges)]
            (recur q d)))))))

(defn part-2
  "Day 06 Part 2"
  [input]
  "Implement this part")
