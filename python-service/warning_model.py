from __future__ import annotations

from typing import Tuple, List

import pandas as pd
from sqlalchemy import text


def score_student(row: pd.Series) -> Tuple[int, str | None, List[str], str]:
    score = 0
    reasons = []

    overdue_count = int(row.get("overdue_count", 0) or 0)
    max_duration_days = int(row.get("max_duration_days", 0) or 0)
    days_since_last_borrow = row.get("days_since_last_borrow")
    total_borrow_count = int(row.get("total_borrow_count", 0) or 0)
    recent_30_borrow_count = int(row.get("recent_30_borrow_count", 0) or 0)
    previous_30_borrow_count = int(row.get("previous_30_borrow_count", 0) or 0)
    main_category_ratio = float(row.get("main_category_ratio", 0) or 0)

    anomaly_score = float(row.get("anomaly_score", 0) or 0)
    is_anomaly = int(row.get("is_anomaly", 0) or 0)
    profile_name = row.get("profile_name")

    # 规则1：逾期情况
    if overdue_count >= 2:
        score += 40
        reasons.append("存在多次逾期记录")
    elif overdue_count == 1:
        score += 20
        reasons.append("存在逾期记录")

    # 规则2：借阅时长
    if max_duration_days >= 45:
        score += 30
        reasons.append("最长借阅时长超过45天")
    elif max_duration_days >= 30:
        score += 20
        reasons.append("最长借阅时长超过30天")
    elif max_duration_days >= 15:
        score += 10
        reasons.append("借阅时长偏长")

    # 规则3：借阅活跃度
    if pd.isna(days_since_last_borrow) or days_since_last_borrow is None:
        score += 20
        reasons.append("暂无借阅行为记录")
    else:
        days_since_last_borrow = int(days_since_last_borrow)
        if days_since_last_borrow >= 60:
            score += 20
            reasons.append("近60天无借阅行为")
        elif days_since_last_borrow >= 30:
            score += 10
            reasons.append("近30天借阅活跃度下降")

    if previous_30_borrow_count >= 2 and recent_30_borrow_count <= previous_30_borrow_count / 2:
        score += 15
        reasons.append("近30天借阅量较前30天下降超过50%")

    # 规则4：阅读类别单一
    if total_borrow_count >= 3 and main_category_ratio >= 0.8:
        score += 15
        reasons.append("近期阅读类别过于单一")

    # 新增：异常检测结果并入评分
    if is_anomaly == 1:
        score += 15
        reasons.append("异常检测识别为行为异常样本")

    # 异常分数阈值可以按你跑出来的数据再微调
    if anomaly_score >= 0.75:
        score += 15
        reasons.append("异常分数较高，阅读模式明显偏离群体")
    elif anomaly_score >= 0.55:
        score += 8
        reasons.append("异常分数偏高，存在阅读行为异常倾向")

    # 新增：某些画像本身可作为辅助提示
    if profile_name == "低活跃风险型":
        score += 10
        reasons.append("聚类画像显示为低活跃风险型")

    score = min(score, 100)

    if score >= 70:
        risk_level = "高风险"
    elif score >= 35:
        risk_level = "中风险"
    elif score >= 10:
        risk_level = "低风险"
    else:
        risk_level = None

    if risk_level == "高风险":
        suggestion = "建议班主任与心理教师重点关注，结合访谈和规范量表复核并持续跟踪；本结果仅为阅读行为筛查，不作心理诊断。"
    elif risk_level == "中风险":
        suggestion = "建议持续观察借阅行为与画像变化，适当开展阅读引导和沟通；本结果仅为阅读行为筛查，不作心理诊断。"
    elif risk_level == "低风险":
        suggestion = "建议常规关注并持续跟踪阅读画像与活跃度变化；本结果仅为阅读行为筛查，不作心理诊断。"
    else:
        suggestion = ""

    return score, risk_level, reasons, suggestion


def build_warning_records(features_df: pd.DataFrame, profile_df: pd.DataFrame | None = None) -> pd.DataFrame:
    if features_df.empty:
        return pd.DataFrame()

    merged_df = features_df.copy()

    if profile_df is not None and not profile_df.empty:
        merged_df = merged_df.merge(
            profile_df[[
                "student_id",
                "profile_name",
                "profile_desc",
                "anomaly_score",
                "is_anomaly"
            ]],
            on="student_id",
            how="left"
        )
    else:
        merged_df["profile_name"] = None
        merged_df["profile_desc"] = None
        merged_df["anomaly_score"] = 0
        merged_df["is_anomaly"] = 0

    result = []

    for _, row in merged_df.iterrows():
        score, risk_level, reasons, suggestion = score_student(row)

        if not risk_level:
            continue

        result.append({
            "student_id": int(row["student_id"]),
            "risk_level": risk_level,
            "warning_score": int(score),
            "warning_reason": "；".join(reasons),
            "suggestion": suggestion,
            "last_borrow_time": row.get("last_borrow_time"),
            "overdue_count": int(row.get("overdue_count", 0) or 0),
            "max_duration_days": int(row.get("max_duration_days", 0) or 0),
            "main_category_ratio": float(row.get("main_category_ratio", 0) or 0),
            "anomaly_score": float(row.get("anomaly_score", 0) or 0),
            "is_anomaly": int(row.get("is_anomaly", 0) or 0),
            "profile_name": row.get("profile_name"),
            "profile_desc": row.get("profile_desc")
        })

    return pd.DataFrame(result)


def save_warning_records(warning_df: pd.DataFrame, engine) -> None:
    with engine.begin() as conn:
        conn.execute(text("DELETE FROM warning_record"))

    if warning_df.empty:
        return

    warning_df.to_sql(
        "warning_record",
        engine,
        if_exists="append",
        index=False,
        method="multi"
    )
