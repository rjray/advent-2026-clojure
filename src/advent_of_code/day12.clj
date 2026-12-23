(ns advent-of-code.day12
  (:require [advent-of-code.utils :as u]
            [clojure.string :as str]))

;; After trying a number of A*-based and other search-based approaches, I've
;; decided to emulate a Python-implemented algorithm. It comes from reddit:
;; https://www.reddit.com/r/adventofcode/comments/1yivsbb/2026_day_12_solutions/19u185rk1f544/
;; The stacking of nested loops is a bit of a challenge for my level of Clojure
;; know-how.

(def ^:private dirs  [[0 -1] [-1 0] [0 1] [1 0]])
(def ^:private moves (seq "WNES"))
(def ^:private mdirs (into {} (map vector moves dirs)))
(def ^:private flip  {\W \E, \N \S, \E \W, \S \N})

(defn- ->maps-table
  "Convert the list of triples into a table of maps"
  [triples]
  (reduce (fn [maps [key rec mun]]
            (assoc-in (assoc-in maps [:mundane key] mun) [:recursive key] rec))
          {:recursive {}, :mundane   {}}
          (for [[id-line rec mun] triples
                :let [room (first (subs id-line 6 7))]]
            [room (u/to-matrix rec) (u/to-matrix mun)])))

(defn- innermost
  "This is the inner-most loop of the algorithm, which handles the d2 for-loop"
  [state y x d1 cur-room]
  (let [{within? :within?, depth :depth} state,
        paths                            (depth (get-in cur-room [y x]))]
    (reduce (fn [state d2]
              (let [room    (:room state)
                    to-do   (:to-do state)
                    fl      (flip d2)
                    [dy dx] (mdirs d2)
                    [y2 x2] (u/vadd [y x] [dy dx])]
                (if (not (within? y2 x2))
                  state
                  (let [path-len (+ (get-in room [y x d1])
                                    (get-in paths [d1 d2]))]
                    (if (or (not (contains? (get-in room [y2 x2]) fl))
                            (> (get-in room [y2 x2 fl]) path-len))
                      (assoc state
                             :room  (assoc-in room [y2 x2 fl] path-len)
                             :to-do (conj to-do [y2 x2 fl]))
                      state)))))
            state (keys (paths d1)))))

(defn- path-lengths
  "Second-level loop, the while-loop of the inner algorithm"
  [rooms depth within? name room to-do]
  (loop [state {:to-do to-do, :room room, :depth depth, :within? within?}]
    (let [{to-do :to-do, room :room} state]
      (cond
        (empty? to-do) room
        :else          (recur (reduce (fn [state [y x d1]]
                                        (innermost state y x d1 (rooms name)))
                                      (assoc state :to-do #{}) to-do))))))

(defn- inner-doors
  "The inner 'doors' loop, where `out` is calculated to update `ndepth`"
  [ndepth doors door name cur-room depth room]
  (loop [[d1 & ds] doors, out {}]
    (cond
      (nil? d1)   (if (empty? out)
                    ndepth
                    (assoc-in ndepth [name door] out))
      (= d1 door) (let [[y x]     (doors d1)
                        door-dirs (depth (get-in cur-room [y x]))]
                    (if (contains? door-dirs d1)
                      (let [out (reduce (fn [out d2]
                                          (if (contains? (get-in room [y x]) d2)
                                            (let [path-len (+ (get-in room
                                                                      [y x d2])
                                                              (get-in door-dirs
                                                                      [y x]))]
                                              (if (or (not (contains? out d1))
                                                      (> (out d1) path-len))
                                                (assoc out d1 path-len)
                                                out))
                                            out))
                                        out (door-dirs d1))]
                        (recur ds out))
                      (recur ds out))))))

(defn- doors-loop
  "First-level inner-loop for the `navigate` algorithm."
  [ndepth depth within? rooms name doors room]
  (reduce (fn [ndepth door]
            (let [[y x] (doors door)
                  room  (path-lengths rooms
                                      depth
                                      within?
                                      name
                                      (assoc-in room [y x door] 0)
                                      #{(conj (doors door) door)})]
              (inner-doors ndepth doors door name (rooms name) depth room)))
          ndepth moves))

(defn- navigate
  "Do the 'navigation' algorithm from the borrowed example, filling in values
  within `depth` and returning the updated depth-table."
  [{:keys [within? blank doors depth rooms]}]
  (reduce (fn [ndepth name]
            (doors-loop (assoc ndepth name {})
                        depth
                        within?
                        rooms
                        name
                        doors
                        blank))
          {} (keys rooms)))

(defn- solve
  "Solve the path-length problem given the sets of recursive and mundane maps"
  [{:keys [recursive mundane]}]
  (let [height  (count (recursive \T))
        width   (count (first (recursive \T)))
        blank   (u/create-field height width {})
        within? (fn [y x] (and (<= 0 y) (< y height) (<= 0 x) (< x width)))
        doors   (into {} (map vector moves [[(int (/ height 2)) 0]
                                            [0 (int (/ width 2))]
                                            [(int (/ height 2)) (dec width)]
                                            [(dec height) (int (/ width 2))]]))
        depth   {\# {}, \. (into {} (for [d1 moves]
                                      [d1 (into {} (for [d2 moves
                                                         :when (not= d1 d2)]
                                                     [d2 1]))]))}
        depth   (navigate {:within? within?
                           :blank   blank
                           :doors   doors
                           :depth   depth
                           :rooms   mundane})
        depth   (last (take 9 (iterate navigate {:within? within?
                                                 :blank   blank
                                                 :doors   doors
                                                 :depth   depth
                                                 :rooms   recursive})))
        depth   (navigate {:within? within?
                           :blank   blank
                           :doors   doors
                           :depth   depth
                           :rooms   {\T (recursive \T)}})]
    (dec (get-in depth [\T \W \E]))))

(defn part-1
  "Day 12 Part 1"
  [input]
  (-> input
      (str/split #"\n\n\n")
      (->> (mapcat u/to-blocks) (partition 3))
      ->maps-table
      solve))

(defn part-2
  "Day 12 Part 2"
  [_]
  "Merry Christmas!")
