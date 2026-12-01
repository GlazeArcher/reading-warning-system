from __future__ import annotations

import math

import pandas as pd


CATEGORY_COLUMNS = [
    "文学",
    "科普",
    "历史",
    "心理成长",
    "童话寓言",
    "古典文学",
    "科幻小说"
]


def load_source_data(engine):
    students = pd.read_sql("SELECT * FROM student", engine)
    books = pd.read_sql("SELECT * FROM book", engine)
    borrow_records = pd.read_sql("SELECT * FROM borrow_record", engine)

    if not borrow_records.empty:
        for col in ["borrow_time", "return_time", "create_time", "update_time"]:
            if col in borrow_records.columns:
                borrow_records[col] = pd.to_datetime(borrow_records[col], errors="coerce")

    return students, books, borrow_records


def build_student_features(students: pd.DataFrame,
                           books: pd.DataFrame,
                           borrow_records: pd.DataFrame,
                           analysis_date: str | pd.Timestamp | None = None) -> pd.DataFrame:
    if students.empty:
        return pd.DataFrame()

    merged = borrow_records.copy()

    if not books.empty and "book_id" in merged.columns:
        merged = merged.merge(
            books[["id", "category"]],
            left_on="book_id",
            right_on="id",
            how="left",
            suffixes=("", "_book")
        )

    reference_date = (
        pd.Timestamp(analysis_date).normalize()
        if analysis_date
        else pd.Timestamp.now().normalize()
    )
    result = []

    for _, stu in students.iterrows():
        student_id = stu["id"]
        if "student_id" in merged.columns:
            stu_borrow = merged[merged["student_id"] == student_id].copy()
        else:
            stu_borrow = pd.DataFrame()

        total_borrow_count = int(len(stu_borrow))
        recent_30_borrow_count = 0
        previous_30_borrow_count = 0
        activity_change_rate = 0.0
        weekly_borrow_frequency = 0.0
        overdue_count = 0
        max_duration_days = 0
        avg_duration_days = 0.0
        duration_std_days = 0.0
        long_borrow_ratio = 0.0
        last_borrow_time = pd.NaT
        days_since_last_borrow = None
        category_diversity = 0
        main_category_ratio = 0.0
        category_entropy = 0.0
        category_switch_rate = 0.0
        weekend_borrow_ratio = 0.0
        after_school_borrow_ratio = 0.0
        top_categories = []

        category_ratio_map = {f"ratio_{c}": 0.0 for c in CATEGORY_COLUMNS}

        if not stu_borrow.empty:
            if "borrow_time" in stu_borrow.columns:
                valid_times = stu_borrow["borrow_time"].dropna()
                recent_30_borrow_count = int(
                    ((stu_borrow["borrow_time"] >= reference_date - pd.Timedelta(days=30)) &
                     (stu_borrow["borrow_time"] < reference_date + pd.Timedelta(days=1))).sum()
                )
                previous_30_borrow_count = int(
                    ((stu_borrow["borrow_time"] >= reference_date - pd.Timedelta(days=60)) &
                     (stu_borrow["borrow_time"] < reference_date - pd.Timedelta(days=30))).sum()
                )
                if previous_30_borrow_count > 0:
                    activity_change_rate = round(
                        (recent_30_borrow_count - previous_30_borrow_count) /
                        previous_30_borrow_count,
                        4
                    )

                last_borrow_time = valid_times.max() if not valid_times.empty else pd.NaT
                if pd.notna(last_borrow_time):
                    days_since_last_borrow = max(
                        int((reference_date - last_borrow_time.normalize()).days),
                        0
                    )

                if not valid_times.empty:
                    active_days = max((valid_times.max() - valid_times.min()).days + 1, 7)
                    weekly_borrow_frequency = round(total_borrow_count / (active_days / 7), 4)
                    weekend_borrow_ratio = round(
                        float((valid_times.dt.dayofweek >= 5).mean()),
                        4
                    )
                    after_school_borrow_ratio = round(
                        float((valid_times.dt.hour >= 16).mean()),
                        4
                    )

            if "status" in stu_borrow.columns:
                overdue_count = int((stu_borrow["status"] == "逾期").sum())

            if "duration_days" in stu_borrow.columns:
                durations = pd.to_numeric(stu_borrow["duration_days"], errors="coerce").fillna(0)
                max_duration_days = int(durations.max()) if not durations.empty else 0
                avg_duration_days = round(float(durations.mean()), 2) if not durations.empty else 0.0
                duration_std_days = round(float(durations.std(ddof=0)), 2) if not durations.empty else 0.0
                long_borrow_ratio = round(float((durations >= 30).mean()), 4) if not durations.empty else 0.0

            if "category" in stu_borrow.columns:
                categories = stu_borrow["category"].dropna().astype(str)
                category_diversity = int(categories.nunique())

                if not categories.empty:
                    category_counts = categories.value_counts()
                    main_category_ratio = round(float(category_counts.iloc[0] / len(categories)), 2)
                    top_categories = category_counts.head(3).index.tolist()
                    probabilities = category_counts / len(categories)
                    category_entropy = round(
                        float(-sum(p * math.log(p) for p in probabilities if p > 0)),
                        4
                    )

                    ordered = stu_borrow.dropna(subset=["category"]).copy()
                    if "borrow_time" in ordered.columns:
                        ordered = ordered.sort_values("borrow_time")
                    ordered_categories = ordered["category"].astype(str).tolist()
                    if len(ordered_categories) >= 2:
                        switches = sum(
                            left != right
                            for left, right in zip(ordered_categories, ordered_categories[1:])
                        )
                        category_switch_rate = round(switches / (len(ordered_categories) - 1), 4)

                    total_categories = len(categories)
                    for category_name in CATEGORY_COLUMNS:
                        category_ratio_map[f"ratio_{category_name}"] = round(
                            float((categories == category_name).sum() / total_categories), 4
                        )

        row_data = {
            "student_id": int(student_id),
            "student_no": stu.get("student_no"),
            "student_name": stu.get("name"),
            "grade": stu.get("grade"),
            "class_name": stu.get("class_name"),
            "total_borrow_count": total_borrow_count,
            "recent_30_borrow_count": recent_30_borrow_count,
            "previous_30_borrow_count": previous_30_borrow_count,
            "activity_change_rate": activity_change_rate,
            "weekly_borrow_frequency": weekly_borrow_frequency,
            "overdue_count": overdue_count,
            "max_duration_days": max_duration_days,
            "avg_duration_days": avg_duration_days,
            "duration_std_days": duration_std_days,
            "long_borrow_ratio": long_borrow_ratio,
            "last_borrow_time": last_borrow_time,
            "days_since_last_borrow": days_since_last_borrow,
            "category_diversity": category_diversity,
            "main_category_ratio": main_category_ratio,
            "category_entropy": category_entropy,
            "category_switch_rate": category_switch_rate,
            "weekend_borrow_ratio": weekend_borrow_ratio,
            "after_school_borrow_ratio": after_school_borrow_ratio,
            "top_categories": top_categories
        }
        row_data.update(category_ratio_map)
        result.append(row_data)

    return pd.DataFrame(result)
