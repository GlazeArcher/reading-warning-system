from __future__ import annotations

import sys
import unittest
from pathlib import Path

import pandas as pd

SERVICE_DIR = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(SERVICE_DIR))

from clustering_model import build_student_profiles
from feature_engineering import build_student_features
from warning_model import score_student


class FeatureEngineeringTests(unittest.TestCase):
    def test_builds_deterministic_activity_and_diversity_features(self):
        students = pd.DataFrame([
            {"id": 1, "student_no": "S001", "name": "测试学生", "grade": "七年级", "class_name": "1班"}
        ])
        books = pd.DataFrame([
            {"id": 10, "category": "文学"},
            {"id": 11, "category": "科普"},
            {"id": 12, "category": "历史"},
        ])
        borrows = pd.DataFrame([
            {"student_id": 1, "book_id": 10, "borrow_time": "2026-05-05 10:00:00", "duration_days": 10, "status": "已归还"},
            {"student_id": 1, "book_id": 11, "borrow_time": "2026-05-20 16:30:00", "duration_days": 20, "status": "已归还"},
            {"student_id": 1, "book_id": 12, "borrow_time": "2026-06-20 09:00:00", "duration_days": 35, "status": "逾期"},
        ])
        borrows["borrow_time"] = pd.to_datetime(borrows["borrow_time"])

        features = build_student_features(students, books, borrows, "2026-06-30")
        row = features.iloc[0]

        self.assertEqual(1, row["recent_30_borrow_count"])
        self.assertEqual(2, row["previous_30_borrow_count"])
        self.assertEqual(-0.5, row["activity_change_rate"])
        self.assertEqual(3, row["category_diversity"])
        self.assertEqual(1.0, row["category_switch_rate"])
        self.assertEqual(1, row["overdue_count"])


class ModelTests(unittest.TestCase):
    def test_profile_builder_accepts_non_contiguous_dataframe_index(self):
        features = pd.DataFrame([
            {"student_id": 1, "total_borrow_count": 5, "recent_30_borrow_count": 3, "category_diversity": 3},
            {"student_id": 2, "total_borrow_count": 2, "recent_30_borrow_count": 0, "days_since_last_borrow": 80},
            {"student_id": 3, "total_borrow_count": 4, "recent_30_borrow_count": 1, "main_category_ratio": 0.8},
        ], index=[10, 20, 30])

        profiles = build_student_profiles(features)

        self.assertEqual([1, 2, 3], profiles["student_id"].tolist())
        self.assertTrue(profiles["anomaly_score"].between(0, 1).all())

    def test_warning_score_is_capped_and_contains_non_diagnostic_notice(self):
        score, risk, reasons, suggestion = score_student(pd.Series({
            "overdue_count": 3,
            "max_duration_days": 70,
            "days_since_last_borrow": 90,
            "total_borrow_count": 10,
            "main_category_ratio": 0.95,
            "previous_30_borrow_count": 6,
            "recent_30_borrow_count": 0,
            "anomaly_score": 0.95,
            "is_anomaly": 1,
            "profile_name": "低活跃风险型",
        }))

        self.assertEqual(100, score)
        self.assertEqual("高风险", risk)
        self.assertIn("下降超过50%", "；".join(reasons))
        self.assertIn("不作心理诊断", suggestion)


if __name__ == "__main__":
    unittest.main()
