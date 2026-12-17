#!/usr/bin/env python3
"""Offline regression of release evidence: no GitHub credentials or game needed."""
import tempfile
import unittest
from urllib.parse import parse_qs, urlsplit
from pathlib import Path
from gate import evaluate, evaluate_workflow, validate_manifest

SHA="a"*40
OLD="b"*40
NAME="qa-example.yml"
def run(number=1, attempt=1, sha=SHA, status="completed", conclusion="success"):
    return {"id":number*100+attempt,"head_sha":sha,"run_number":number,"run_attempt":attempt,
            "status":status,"conclusion":conclusion,"html_url":"https://example.invalid/run"}
def job(n=1, status="completed", conclusion="success"):
    return {"name":f"test-{n}","id":n,"status":status,"conclusion":conclusion}
def api(runs, jobs):
    def fetch(path):
        if "/workflows/" in path:
            assert "head_sha="+SHA in path
            return {"workflow_runs":runs,"total_count":len(runs)}
        assert "filter=latest" in path
        return {"jobs":jobs,"total_count":len(jobs)}
    return fetch
def manifest(gaps=None):
    return {"schema":1,"required":[NAME],"unclosed_coverage":gaps or []}

class GateTests(unittest.TestCase):
    def verdict(self, runs, jobs):
        return evaluate_workflow(api(runs,jobs),NAME,SHA)["status"]

    def test_exact_sha_success(self):
        self.assertEqual(self.verdict([run()],[job()]),"PASS")

    def test_historical_success_is_missing(self):
        self.assertEqual(self.verdict([run(sha=OLD)],[job()]),"MISSING")

    def test_latest_failure_beats_older_success(self):
        self.assertEqual(self.verdict([run(),run(2,conclusion="failure")],[job()]),"FAILURE")

    def test_latest_attempt_pending_beats_success(self):
        self.assertEqual(self.verdict([run(),run(attempt=2,status="queued",conclusion=None)],[job()]),"RUNNING")

    def test_latest_attempt_failure_beats_success(self):
        self.assertEqual(self.verdict([run(),run(attempt=2,conclusion="failure")],[job()]),"FAILURE")

    def test_skipped_and_neutral_jobs_block_green_workflow(self):
        for conclusion in ("skipped","neutral","cancelled","failure",None):
            with self.subTest(conclusion=conclusion):
                self.assertEqual(self.verdict([run()],[job(),job(2,conclusion=conclusion)]),"INCOMPLETE_JOBS")

    def test_unfinished_job_blocks_green_workflow(self):
        self.assertEqual(self.verdict([run()],[job(status="in_progress",conclusion=None)]),"INCOMPLETE_JOBS")

    def test_empty_jobs_block_green_workflow(self):
        self.assertEqual(self.verdict([run()],[]),"INCOMPLETE_JOBS")

    def test_api_error_cannot_pass(self):
        def fail(_):raise OSError("network")
        self.assertEqual(evaluate_workflow(fail,NAME,SHA)["status"],"ERROR")

    def test_paginated_jobs_include_failure_on_second_page(self):
        def fetch(path):
            if "/workflows/" in path:return {"workflow_runs":[run()],"total_count":1}
            page=parse_qs(urlsplit(path).query)["page"]
            if page==["1"]:return {"jobs":[job(i) for i in range(100)],"total_count":101}
            self.assertEqual(page,["2"])
            return {"jobs":[job(101,conclusion="skipped")],"total_count":101}
        self.assertEqual(evaluate_workflow(fetch,NAME,SHA)["status"],"INCOMPLETE_JOBS")

    def test_truncated_job_page_blocks_pass(self):
        def fetch(path):
            if "/workflows/" in path:return {"workflow_runs":[run()],"total_count":1}
            return {"jobs":[job()],"total_count":2}
        self.assertEqual(evaluate_workflow(fetch,NAME,SHA)["status"],"ERROR")

    def test_defects_and_coverage_block_release(self):
        fetch=api([run()],[job()])
        for defects,gaps in [([{"id":"D1","status":"OPEN"}],[]),([],["natural journey"]),([{"id":"D1","status":"PARTIALLY_VERIFIED"}],[])]:
            self.assertEqual(evaluate(fetch,manifest(gaps),defects,SHA)["status"],"INCOMPLETE")
        self.assertEqual(evaluate(fetch,manifest(),[{"id":"D1","status":"FIXED_VERIFIED"}],SHA)["status"],"PASS")

    def test_manifest_validation(self):
        with tempfile.TemporaryDirectory() as d:
            root=Path(d)
            (root/".github/workflows").mkdir(parents=True)
            (root/".github/workflows"/NAME).touch()
            validate_manifest(manifest(),root)
            for invalid in [[],[NAME,NAME],["../outside.yml"],["missing.yml"]]:
                with self.subTest(invalid=invalid):
                    with self.assertRaises(ValueError):
                        validate_manifest(dict(manifest(),required=invalid),root)

if __name__=="__main__":
    unittest.main(verbosity=2)
