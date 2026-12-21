(ns atlas.adapter.port-workflow
  "EXPERIMENTAL (see EXPERIMENTAL.md) — execution bridge for
   port.workflow/producer multimethods.

   port.workflow/producer dispatch convention:
     (port.workflow/producer dispatch-key opts deps)
       -> [signal seconds-to-delay result]

   This differs from the ig/init-key pattern (see atlas.adapter.tilakone/exec)
   where init-key returns a producer-fn that is called separately with context.

   Usage:
     :atlas/impl (atlas.adapter.port-workflow/exec ::spec.workflow.lbi/search-instant)
     :atlas/impl (atlas.adapter.port-workflow/exec ::my.workflow/step 'my.app.port.workflow/producer)")

(defn exec
  "Build an :atlas/impl function that delegates to a port.workflow/producer
   multimethod.

   dispatch-key: the defmethod dispatch value
                 (e.g. :spec.workflow.lbi/search-instant)

   producer-sym: the multimethod's fully qualified symbol, resolved lazily
                 (default 'port.workflow/producer)

   Returns a (fn [deps context]) that:
     1. Resolves producer-sym lazily (no compile-time dep)
     2. Calls (producer dispatch-key context deps)
     3. Zipmaps result with [:workflow/signal :async/seconds-to-delay dispatch-key]

   Result map shape: {:workflow/signal    :spec.workflow/success
                      :async/seconds-to-delay 0
                      <dispatch-key>      <result-value>}"
  ([dispatch-key]
   (exec dispatch-key 'port.workflow/producer))
  ([dispatch-key producer-sym]
   (let [response-keys [:workflow/signal :async/seconds-to-delay dispatch-key]]
     (fn [args]
       (let [producer (requiring-resolve producer-sym)
             result   (producer dispatch-key args args)]
         (zipmap response-keys result))))))


