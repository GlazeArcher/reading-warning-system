from __future__ import annotations

import os

import numpy as np
import pandas as pd

os.environ.setdefault("LOKY_MAX_CPU_COUNT", "1")

from sklearn.cluster import KMeans
from sklearn.ensemble import IsolationForest
from sklearn.preprocessing import StandardScaler
from sqlalchemy import text


FEATURE_COLUMNS = [
    "total_borrow_count",
    "recent_30_borrow_count",
    "previous_30_borrow_count",
    "activity_change_rate",
    "weekly_borrow_frequency",
    "overdue_count",
    "max_duration_days",
    "avg_duration_days",
    "duration_std_days",
    "long_borrow_ratio",
    "days_since_last_borrow",
    "category_diversity",
    "main_category_ratio",
    "category_entropy",
    "category_switch_rate",
    "weekend_borrow_ratio",
    "after_school_borrow_ratio",
    "ratio_文学",
    "ratio_科普",
    "ratio_历史",
    "ratio_心理成长",
    "ratio_童话寓言",
    "ratio_古典文学",
    "ratio_科幻小说"
]


def build_cluster_input(features_df: pd.DataFrame) -> pd.DataFrame:
    if features_df.empty:
        return pd.DataFrame()

    data = features_df.copy()

    for col in FEATURE_COLUMNS:
        if col not in data.columns:
            data[col] = 0

    data["days_since_last_borrow"] = data["days_since_last_borrow"].fillna(999)
    return data[["student_id"] + FEATURE_COLUMNS].copy()


def _label_cluster(center: pd.Series) -> tuple[str, str]:
    if center["recent_30_borrow_count"] >= 2 and (
        center["category_diversity"] >= 3 or center["category_entropy"] >= 1.0
    ):
        return "高活跃多元型", "借阅活跃度较高，阅读类别丰富，表现出较强的多元化阅读倾向。"

    if center["main_category_ratio"] >= 0.7 and center["total_borrow_count"] >= 3:
        return "单一偏好沉浸型", "长期集中在少数类别阅读，阅读兴趣聚焦明显。"

    if (center["days_since_last_borrow"] >= 30 or center["overdue_count"] >= 1 or
            center["activity_change_rate"] <= -0.5):
        return "低活跃风险型", "近期借阅活跃度偏低，且存在一定异常阅读行为特征。"

    if center["ratio_心理成长"] >= 0.3 or center["ratio_童话寓言"] >= 0.3:
        return "成长关怀型", "阅读内容偏向成长支持与情绪调适类图书。"

    return "稳定成长型", "阅读行为相对稳定，借阅特征处于正常发展区间。"


def build_student_profiles(features_df: pd.DataFrame) -> pd.DataFrame:
    if features_df.empty:
        return pd.DataFrame()

    model_input = build_cluster_input(features_df)
    if model_input.empty:
        return pd.DataFrame()

    x = model_input[FEATURE_COLUMNS].fillna(0)

    scaler = StandardScaler()
    x_scaled = scaler.fit_transform(x)

    n_samples = len(model_input)
    if n_samples <= 1:
        cluster_labels = [0] * n_samples
        cluster_centers_df = pd.DataFrame([x.mean()])
    else:
        distinct_samples = max(1, len(x.drop_duplicates()))
        n_clusters = min(4, n_samples, distinct_samples)
        kmeans = KMeans(n_clusters=n_clusters, random_state=42, n_init=10)
        cluster_labels = kmeans.fit_predict(x_scaled)

        centers_scaled = kmeans.cluster_centers_
        centers = scaler.inverse_transform(centers_scaled)
        cluster_centers_df = pd.DataFrame(centers, columns=FEATURE_COLUMNS)

    # 异常检测
    if n_samples >= 3:
        iso = IsolationForest(contamination=0.2, random_state=42)
        iso.fit(x_scaled)
        raw_risk = -iso.decision_function(x_scaled)
        risk_span = float(raw_risk.max() - raw_risk.min())
        anomaly_raw = (
            (raw_risk - raw_risk.min()) / risk_span
            if risk_span > 0
            else np.zeros(n_samples)
        )
        anomaly_label = iso.predict(x_scaled)  # -1异常, 1正常
    else:
        anomaly_raw = [0.0] * n_samples
        anomaly_label = [1] * n_samples

    result_rows = []

    for position, (_, row) in enumerate(model_input.iterrows()):
        cluster_id = int(cluster_labels[position])
        center = cluster_centers_df.iloc[cluster_id]
        profile_name, profile_desc = _label_cluster(center)

        anomaly_score = round(float(anomaly_raw[position]), 4)
        is_anomaly = 1 if anomaly_label[position] == -1 else 0

        result_rows.append({
            "student_id": int(row["student_id"]),
            "cluster_id": cluster_id,
            "profile_name": profile_name,
            "profile_desc": profile_desc,
            "anomaly_score": anomaly_score,
            "is_anomaly": is_anomaly
        })

    return pd.DataFrame(result_rows)


def save_student_profiles(profile_df: pd.DataFrame, engine) -> None:
    with engine.begin() as conn:
        conn.execute(text("DELETE FROM student_profile"))

    if profile_df.empty:
        return

    profile_df.to_sql(
        "student_profile",
        engine,
        if_exists="append",
        index=False,
        method="multi"
    )
