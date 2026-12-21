(ns atlas.adapter.allium-test
  "The allium emitter over registered :atlas/allium-rule entities. The rule
   ontology itself (dependents, invariants) is tested in atlas core."
  (:require
   [clojure.test :refer [deftest is use-fixtures]]
   [clojure.string :as str]
   [atlas.registry :as registry]
   [atlas.adapter.allium :as allium]))

(use-fixtures :each
  (fn [f]
    (registry/reset-all!)
    (require 'atlas.ontology.execution-function :reload)
    (require 'atlas.ontology.allium-rule :reload)
    (f)
    (registry/reset-all!)))

(defn- seed! []
  (registry/register!
   :fn/start-trial
   :atlas/execution-function
   #{:domain/subscription :operation/create :tier/service}
   {:execution-function/context [:member/id]
    :execution-function/response [:trial/created-on]})
  (registry/register!
   :rule/first-scan-starts-trial
   :atlas/allium-rule
   #{:domain/subscription :operation/create}
   {:rule/name "FirstBankScanStartsTrial"
    :rule/when "BankScanRequested(bank_item)"
    :rule/requires ["not exists Trial{member: bank_item.member}"]
    :rule/ensures ["Trial.created(member: bank_item.member, created_on: now)"]
    :rule/implemented-by :fn/start-trial}))

(deftest emitter-projects-registered-rules
  (seed!)
  (let [{:keys [allium mode]} (allium/registry->allium
                               @registry/registry
                               {:select (fn [cid _] (contains? cid :domain/subscription))
                                :module-name "subscription"})]
    (is (= :project mode))
    (is (str/includes? allium "rule FirstBankScanStartsTrial {"))
    (is (str/includes? allium "-- atlas implemented-by: fn/start-trial"))
    (is (not (str/includes? allium "rule StartTrial"))
        "in :project mode the implementing fn is not scaffolded as a rule of its own")))
