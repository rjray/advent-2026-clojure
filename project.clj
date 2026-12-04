(defproject advent-of-code "0.1.0"
  :description "Advent of Code 2026 Solutions"
  :url "https://github.com/rjray/advent-2026-clojure"
  :license {:name "MIT"
            :url "https://opensource.org/license/mit/"}
  :dependencies [[org.clojure/clojure "1.12.7"]
                 [org.clojure/tools.cli "1.4.256"]
                 [org.clojure/math.numeric-tower "0.1.1"]
                 [org.clojure/math.combinatorics "0.3.2"]
                 [org.clojure/core.match "1.1.1"]
                 [org.clojure/data.priority-map "1.2.1"]]
  ;; Using splint for linting.
  ;; See https://github.com/NoahTheDuke/splint/blob/main/docs/usage.md
  :profiles {:dev {:dependencies [[io.github.noahtheduke/splint "1.25.0"]]}}
  :aliases {"splint" ["run" "-m" "noahtheduke.splint"]}
  :jvm-opts ["-Djdk.attach.allowAttachSelf"]
  :main advent-of-code.core
  :repl-options {:init-ns advent-of-code.core})
