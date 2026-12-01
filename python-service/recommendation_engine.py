from __future__ import annotations

from typing import List, Dict, Any

import pandas as pd
from sqlalchemy import text


def _sort_books_by_popularity(candidates: pd.DataFrame, popularity_map: dict) -> pd.DataFrame:
    if candidates.empty:
        return candidates

    temp = candidates.copy()
    temp["popularity"] = temp["id"].map(popularity_map).fillna(0)
    temp = temp.sort_values(["popularity", "id"], ascending=[False, False])
    return temp


def _append_books(records: List[Dict[str, Any]],
                  added_book_ids: set,
                  books_df: pd.DataFrame,
                  student_id: int,
                  rec_type: str,
                  reason: str,
                  base_score: int,
                  limit: int) -> None:
    order = 0
    for _, book in books_df.iterrows():
        book_id = int(book["id"])
        if book_id in added_book_ids:
            continue

        added_book_ids.add(book_id)
        score = max(base_score - order * 3, 60)

        records.append({
            "student_id": student_id,
            "book_id": book_id,
            "score": score,
            "rec_type": rec_type,
            "rec_reason": reason
        })

        order += 1
        if order >= limit:
            break


def generate_recommendations(features_df: pd.DataFrame,
                             books_df: pd.DataFrame,
                             borrow_records: pd.DataFrame,
                             warning_df: pd.DataFrame,
                             max_items_per_student: int = 6) -> pd.DataFrame:
    if features_df.empty or books_df.empty:
        return pd.DataFrame()

    valid_books = books_df[books_df["status"] == 1].copy()

    popularity_map = (
        borrow_records.groupby("book_id").size().to_dict()
        if not borrow_records.empty else {}
    )

    warning_map = {}
    if warning_df is not None and not warning_df.empty:
        warning_map = dict(zip(warning_df["student_id"], warning_df["risk_level"]))

    result = []

    for _, stu in features_df.iterrows():
        student_id = int(stu["student_id"])
        risk_level = warning_map.get(student_id)
        preferred_categories = stu.get("top_categories", [])
        preferred_categories = preferred_categories if isinstance(preferred_categories, list) else []

        borrowed_book_ids = set()
        if not borrow_records.empty:
            borrowed_book_ids = set(
                borrow_records.loc[borrow_records["student_id"] == student_id, "book_id"]
                .dropna()
                .astype(int)
                .tolist()
            )

        added_book_ids = set()
        current_records: List[Dict[str, Any]] = []

        # 1. 干预推荐
        if risk_level in ["高风险", "中风险"]:
            intervention_categories = ["心理成长"]
            if risk_level == "高风险":
                intervention_categories.append("童话寓言")

            intervention_books = valid_books[
                (~valid_books["id"].isin(borrowed_book_ids)) &
                (valid_books["category"].isin(intervention_categories))
            ]
            intervention_books = _sort_books_by_popularity(intervention_books, popularity_map)

            _append_books(
                records=current_records,
                added_book_ids=added_book_ids,
                books_df=intervention_books,
                student_id=student_id,
                rec_type="干预推荐",
                reason="结合当前风险状态，优先推荐情绪调适与成长支持类图书。",
                base_score=85,
                limit=3
            )

        # 2. 偏好推荐
        if preferred_categories:
            preference_books = valid_books[
                (~valid_books["id"].isin(borrowed_book_ids)) &
                (valid_books["category"].isin(preferred_categories))
            ]
            preference_books = _sort_books_by_popularity(preference_books, popularity_map)

            _append_books(
                records=current_records,
                added_book_ids=added_book_ids,
                books_df=preference_books,
                student_id=student_id,
                rec_type="偏好推荐",
                reason="基于该学生近期借阅偏好，推荐同类别延伸阅读内容。",
                base_score=78,
                limit=3
            )

        # 3. 热门补充推荐
        if len(current_records) < max_items_per_student:
            popular_books = valid_books[
                ~valid_books["id"].isin(borrowed_book_ids)
            ]
            popular_books = _sort_books_by_popularity(popular_books, popularity_map)

            _append_books(
                records=current_records,
                added_book_ids=added_book_ids,
                books_df=popular_books,
                student_id=student_id,
                rec_type="热门推荐",
                reason="结合平台热门借阅情况与阅读多样性需求进行推荐。",
                base_score=70,
                limit=max_items_per_student - len(current_records)
            )

        result.extend(current_records)

    return pd.DataFrame(result)


def save_recommendation_records(recommend_df: pd.DataFrame, engine) -> None:
    with engine.begin() as conn:
        conn.execute(text("DELETE FROM recommendation_record"))

    if recommend_df.empty:
        return

    recommend_df.to_sql(
        "recommendation_record",
        engine,
        if_exists="append",
        index=False,
        method="multi"
    )