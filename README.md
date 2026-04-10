# AI Log Analyzer (Java 1.8 Starter)

This is a starter implementation for EWMS production-support log analysis.

## What is included
- Java 1.8 compatible Maven setup
- Log parser for `timestamp|level|service|message` lines (and fallback support for non-standard lines)
- Built-in noise filtering for high-volume UI navigation/search debug lines (configurable via `AnalyzerConfig`)
- Root cause engine with initial rules:
  - Inventory shortage
  - External timeout
  - Inventory depleted (`goodsAvailQty: 0.0` repeated)
  - Over-picked quantity (`balance to be picked: -X`)
- Confidence-ranked top cause analysis (`top N`) for support triage
- Recommended action text per root-cause for faster first response
- Service entrypoints (`analyzeRawLines`, `analyzeWithTopCauses`) returning filtered analysis results
- Configurable inventory-depleted threshold via system property `-Dailog.inventory.depleted.min.hits=<n>`
- Unit tests for root-cause patterns, ranked output, and noise-filter behavior

## Next steps
1. Add more rule classes for common EWMS failure modes.
2. Expose this service via REST endpoint in your existing application.
3. Persist analyzer results and support feedback to improve rule accuracy.
