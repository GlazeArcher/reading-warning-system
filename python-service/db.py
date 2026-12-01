from sqlalchemy import URL, create_engine
from config import DB_HOST, DB_PORT, DB_USER, DB_PASSWORD, DB_NAME


def get_engine():
    url = URL.create(
        "mysql+pymysql",
        username=DB_USER,
        password=DB_PASSWORD,
        host=DB_HOST,
        port=DB_PORT,
        database=DB_NAME,
        query={"charset": "utf8mb4"},
    )
    return create_engine(url, echo=False)
