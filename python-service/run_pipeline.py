from __future__ import annotations

from pathlib import Path

from config import ANALYSIS_DATE, OUTPUT_DIR
from db import get_engine
from feature_engineering import load_source_data, build_student_features
from warning_model import build_warning_records
from recommendation_engine import generate_recommendations
from clustering_model import build_student_profiles
from sqlalchemy import text


def save_pipeline_results(profile_df, warning_df, recommend_df, engine) -> None:
    """Replace all derived tables in one transaction to avoid partial results."""
    with engine.begin() as conn:
        conn.execute(text("DELETE FROM recommendation_record"))
        conn.execute(text("DELETE FROM warning_record"))
        conn.execute(text("DELETE FROM student_profile"))

        if not profile_df.empty:
            profile_df.to_sql("student_profile", conn, if_exists="append", index=False, method="multi")
        if not warning_df.empty:
            warning_df.to_sql("warning_record", conn, if_exists="append", index=False, method="multi")
        if not recommend_df.empty:
            recommend_df.to_sql("recommendation_record", conn, if_exists="append", index=False, method="multi")


def main():
    print("========== Python 智能分析流程启动 ==========")

    engine = get_engine()
    output_dir = Path(__file__).resolve().parent / OUTPUT_DIR
    output_dir.mkdir(parents=True, exist_ok=True)

    print("1. 读取源数据...")
    students, books, borrow_records = load_source_data(engine)
    print(f"   学生数: {len(students)}")
    print(f"   图书数: {len(books)}")
    print(f"   借阅记录数: {len(borrow_records)}")

    print("2. 提取学生阅读特征...")
    features_df = build_student_features(students, books, borrow_records, ANALYSIS_DATE)
    print(f"   特征行数: {len(features_df)}")
    features_df.to_csv(output_dir / "student_features.csv", index=False, encoding="utf-8-sig")

    print("3. 生成学生阅读画像...")
    profile_df = build_student_profiles(features_df)
    print(f"   画像记录数: {len(profile_df)}")
    print("4. 生成预警记录...")
    warning_df = build_warning_records(features_df, profile_df)
    print(f"   预警记录数: {len(warning_df)}")
    print("5. 生成推荐记录...")
    recommend_df = generate_recommendations(features_df, books, borrow_records, warning_df)
    print(f"   推荐记录数: {len(recommend_df)}")
    print("6. 原子写入分析结果...")
    save_pipeline_results(profile_df, warning_df, recommend_df, engine)

    profile_df.to_csv(output_dir / "student_profiles.csv", index=False, encoding="utf-8-sig")
    warning_df.to_csv(output_dir / "warning_records.csv", index=False, encoding="utf-8-sig")
    recommend_df.to_csv(output_dir / "recommendation_records.csv", index=False, encoding="utf-8-sig")

    print("========== 全流程完成 ==========")
    print(f"输出目录: {output_dir}")


if __name__ == "__main__":
    main()
