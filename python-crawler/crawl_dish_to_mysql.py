#!/usr/bin/env python3
"""
在线抓取菜谱数据并写入 MySQL 的 dish 表。

目标：
1) 使用公开 API 抓取菜品数据（TheMealDB）
2) 映射到现有 dish 表结构
3) 默认插入约 100 条（可通过参数调整）
"""

from __future__ import annotations

import argparse
import datetime as dt
import random
import re
import time
from dataclasses import dataclass
from decimal import Decimal
from typing import Dict, List, Optional, Set, Tuple

import pymysql
import requests


API_SEARCH_BY_LETTER = "https://www.themealdb.com/api/json/v1/1/search.php?f={letter}"
GOOGLE_TRANSLATE_API = "https://translate.googleapis.com/translate_a/single"
REQUEST_TIMEOUT = 12


@dataclass
class DishRecord:
    category_id: int
    name: str
    description: str
    price: Decimal
    image: str
    stock: int
    sales: int
    status: int
    taste_tags: str


@dataclass
class DishSeed:
    id: int
    name: str
    price: Decimal


def build_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="抓取菜品并写入 dish 表")
    parser.add_argument("--host", default="127.0.0.1", help="MySQL 主机")
    parser.add_argument("--port", type=int, default=3306, help="MySQL 端口")
    parser.add_argument("--user", default="root", help="MySQL 用户名")
    parser.add_argument("--password", required=True, help="MySQL 密码")
    parser.add_argument("--database", default="restaurant_db", help="数据库名")
    parser.add_argument("--limit", type=int, default=100, help="目标插入条数")
    parser.add_argument("--min-price", type=float, default=12.0, help="最低价格")
    parser.add_argument("--max-price", type=float, default=68.0, help="最高价格")
    parser.add_argument("--dry-run", action="store_true", help="仅预览，不写入数据库")
    parser.add_argument(
        "--translate-existing",
        action="store_true",
        help="将 dish 表中英文菜名批量翻译为中文（只更新 name 字段）",
    )
    parser.add_argument(
        "--translate-limit",
        type=int,
        default=1000,
        help="英文菜名翻译最大处理数量（仅 --translate-existing 模式生效）",
    )
    parser.add_argument(
        "--seed-orders",
        action="store_true",
        help="生成并写入模拟订单与订单明细（orders + order_detail）",
    )
    parser.add_argument(
        "--order-count",
        type=int,
        default=80,
        help="模拟订单数量（仅 --seed-orders 模式生效）",
    )
    parser.add_argument(
        "--days-span",
        type=int,
        default=12,
        help="模拟订单时间跨度（天，默认近 12 天）",
    )
    parser.add_argument(
        "--normalize-desc-cn",
        action="store_true",
        help="将 dish 描述批量改为贴近菜名的中文简介",
    )
    parser.add_argument(
        "--desc-limit",
        type=int,
        default=5000,
        help="描述修复最大处理数量（仅 --normalize-desc-cn 模式生效）",
    )
    return parser.parse_args()


def get_db_connection(args: argparse.Namespace):
    return pymysql.connect(
        host=args.host,
        port=args.port,
        user=args.user,
        password=args.password,
        database=args.database,
        charset="utf8mb4",
        autocommit=False,
        cursorclass=pymysql.cursors.DictCursor,
    )


def load_categories(conn) -> Dict[str, int]:
    sql = "SELECT id, name FROM category"
    with conn.cursor() as cur:
        cur.execute(sql)
        rows = cur.fetchall()
    if not rows:
        raise RuntimeError("category 表为空，请先准备分类数据。")
    return {str(r["name"]).strip(): int(r["id"]) for r in rows}


def load_existing_dish_names(conn) -> Set[str]:
    sql = "SELECT name FROM dish"
    with conn.cursor() as cur:
        cur.execute(sql)
        rows = cur.fetchall()
    return {str(r["name"]).strip().lower() for r in rows if r.get("name")}


def fetch_all_meals() -> List[dict]:
    all_meals: List[dict] = []
    for letter in "abcdefghijklmnopqrstuvwxyz":
        url = API_SEARCH_BY_LETTER.format(letter=letter)
        try:
            resp = requests.get(url, timeout=REQUEST_TIMEOUT)
            resp.raise_for_status()
            data = resp.json()
            meals = data.get("meals") or []
            all_meals.extend(meals)
        except Exception as exc:
            print(f"[WARN] 抓取字母 {letter} 失败: {exc}")
        time.sleep(0.08)
    return all_meals


def normalize_text(value: Optional[str], max_len: int, fallback: str) -> str:
    text = (value or "").strip()
    if not text:
        text = fallback
    text = re.sub(r"\s+", " ", text)
    return text[:max_len]


def infer_taste_tags(text: str) -> str:
    zh_map = [
        (("spicy", "chili", "pepper", "curry"), "辣"),
        (("sweet", "sugar", "dessert", "honey"), "甜"),
        (("sour", "vinegar", "lemon", "lime"), "酸"),
        (("salty", "salt", "soy"), "咸"),
        (("fresh", "mint", "herb"), "清淡"),
        (("crispy", "fried", "roast"), "香"),
    ]
    lower = text.lower()
    tags: List[str] = []
    for keys, tag in zh_map:
        if any(k in lower for k in keys):
            tags.append(tag)
    if not tags:
        tags = random.choice([["咸", "鲜"], ["酸", "甜"], ["辣", "香"], ["清淡", "鲜"]])
    return ",".join(tags[:3])


def choose_category_id(source_category: str, category_map: Dict[str, int]) -> int:
    source = source_category.lower()
    # 优先按中文名称语义匹配，匹配不上则随机回退到已有分类
    rules = [
        (("beef", "pork", "chicken", "lamb", "goat"), ("肉", "荤")),
        (("seafood", "fish", "prawn", "shrimp"), ("海鲜", "鱼", "虾")),
        (("vegetarian", "vegan"), ("素", "蔬", "青菜")),
        (("dessert",), ("甜品", "饮品")),
        (("pasta", "rice", "noodle"), ("主食", "面", "饭")),
    ]
    for src_words, target_words in rules:
        if any(w in source for w in src_words):
            for cn_name, cid in category_map.items():
                if any(t in cn_name for t in target_words):
                    return cid
    return random.choice(list(category_map.values()))


def meal_to_record(
    meal: dict,
    category_map: Dict[str, int],
    min_price: float,
    max_price: float,
) -> DishRecord:
    name = normalize_text(meal.get("strMeal"), 100, "未知菜品")
    description = normalize_text(meal.get("strInstructions"), 255, f"{name}，口感丰富，值得尝试")
    image = normalize_text(meal.get("strMealThumb"), 255, "https://images.unsplash.com/photo-1546069901-ba9599a7e63c")
    source_category = normalize_text(meal.get("strCategory"), 80, "Misc")
    category_id = choose_category_id(source_category, category_map)

    price = round(random.uniform(min_price, max_price), 2)
    stock = random.randint(60, 120)
    sales = random.randint(80, 600)
    taste_tags = infer_taste_tags(f"{name} {description} {source_category}")

    return DishRecord(
        category_id=category_id,
        name=name,
        description=description,
        price=Decimal(str(price)),
        image=image,
        stock=stock,
        sales=sales,
        status=1,
        taste_tags=taste_tags,
    )


def insert_records(conn, records: List[DishRecord]) -> int:
    sql = """
    INSERT INTO dish
    (category_id, name, description, price, image, stock, sales, status, taste_tags)
    VALUES
    (%s, %s, %s, %s, %s, %s, %s, %s, %s)
    """
    values = [
        (
            r.category_id,
            r.name,
            r.description,
            r.price,
            r.image,
            r.stock,
            r.sales,
            r.status,
            r.taste_tags,
        )
        for r in records
    ]
    with conn.cursor() as cur:
        cur.executemany(sql, values)
    conn.commit()
    return len(values)


def is_chinese_text(text: str) -> bool:
    return bool(re.search(r"[\u4e00-\u9fff]", text))


def looks_english_name(text: str) -> bool:
    if not text:
        return False
    if is_chinese_text(text):
        return False
    return bool(re.search(r"[A-Za-z]", text))


def translate_to_zh(text: str, cache: Dict[str, str]) -> str:
    if text in cache:
        return cache[text]
    params = {
        "client": "gtx",
        "sl": "auto",
        "tl": "zh-CN",
        "dt": "t",
        "q": text,
    }
    resp = requests.get(GOOGLE_TRANSLATE_API, params=params, timeout=REQUEST_TIMEOUT)
    resp.raise_for_status()
    payload = resp.json()
    translated = ""
    if isinstance(payload, list) and payload and isinstance(payload[0], list):
        translated = "".join(
            item[0] for item in payload[0] if isinstance(item, list) and item and item[0]
        )
    translated = normalize_text(translated, 100, text)
    cache[text] = translated
    return translated


def update_english_names_to_chinese(conn, limit: int, dry_run: bool) -> int:
    sql_select = "SELECT id, name FROM dish ORDER BY id ASC LIMIT %s"
    with conn.cursor() as cur:
        cur.execute(sql_select, (limit,))
        rows = cur.fetchall()

    candidates = [r for r in rows if looks_english_name(str(r.get("name") or "").strip())]
    if not candidates:
        print("[INFO] 未发现需要翻译的英文菜名。")
        return 0

    print(f"[INFO] 检测到 {len(candidates)} 条英文菜名，开始翻译...")
    cache: Dict[str, str] = {}
    update_values = []
    for row in candidates:
        raw_name = str(row["name"]).strip()
        try:
            zh_name = translate_to_zh(raw_name, cache)
        except Exception as exc:
            print(f"[WARN] 翻译失败，跳过 '{raw_name}': {exc}")
            continue
        if not zh_name or zh_name == raw_name:
            continue
        update_values.append((zh_name, int(row["id"])))
        time.sleep(0.05)

    if not update_values:
        print("[INFO] 没有可更新的数据。")
        return 0

    print(f"[INFO] 计划更新 {len(update_values)} 条菜名为中文")
    if dry_run:
        print("[INFO] dry-run 模式，不执行更新。")
        return len(update_values)

    sql_update = "UPDATE dish SET name = %s WHERE id = %s"
    with conn.cursor() as cur:
        cur.executemany(sql_update, update_values)
    conn.commit()
    print(f"[OK] 更新完成，成功更新 {len(update_values)} 条。")
    return len(update_values)


def build_cn_description(name: str, taste_tags: str) -> str:
    tags = [t.strip() for t in (taste_tags or "").split(",") if t.strip()]
    tag_text = "、".join(tags[:2]) if tags else "经典"
    templates = [
        f"{name}，口感{tag_text}，现做现上，推荐尝试。",
        f"精选食材制作{name}，风味{tag_text}，分量十足。",
        f"{name}，味道{tag_text}，层次丰富，老少皆宜。",
        f"招牌{name}，口味{tag_text}，香气浓郁，回味十足。",
    ]
    return normalize_text(random.choice(templates), 255, f"{name}，经典风味，推荐尝试。")


def normalize_dish_descriptions_to_cn(conn, limit: int, dry_run: bool) -> int:
    sql_select = "SELECT id, name, description, taste_tags FROM dish ORDER BY id ASC LIMIT %s"
    with conn.cursor() as cur:
        cur.execute(sql_select, (limit,))
        rows = cur.fetchall()

    if not rows:
        print("[INFO] dish 表没有可处理数据。")
        return 0

    update_values = []
    for row in rows:
        dish_id = int(row["id"])
        name = normalize_text(str(row.get("name") or ""), 100, "菜品")
        old_desc = str(row.get("description") or "").strip()
        taste_tags = str(row.get("taste_tags") or "").strip()
        new_desc = build_cn_description(name, taste_tags)
        # 避免重复更新完全一致内容
        if old_desc == new_desc:
            continue
        update_values.append((new_desc, dish_id))

    if not update_values:
        print("[INFO] 没有需要更新的描述。")
        return 0

    print(f"[INFO] 计划更新 {len(update_values)} 条菜品描述为中文风格")
    if dry_run:
        print("[INFO] dry-run 模式，不执行更新。")
        return len(update_values)

    sql_update = "UPDATE dish SET description = %s WHERE id = %s"
    with conn.cursor() as cur:
        cur.executemany(sql_update, update_values)
    conn.commit()
    print(f"[OK] 更新完成，成功更新 {len(update_values)} 条描述。")
    return len(update_values)


def load_user_ids(conn) -> List[int]:
    sql = "SELECT id FROM user WHERE status = 1"
    with conn.cursor() as cur:
        cur.execute(sql)
        rows = cur.fetchall()
    return [int(r["id"]) for r in rows]


def load_dish_pool(conn) -> List[DishSeed]:
    sql = "SELECT id, name, price FROM dish WHERE status = 1"
    with conn.cursor() as cur:
        cur.execute(sql)
        rows = cur.fetchall()
    pool: List[DishSeed] = []
    for r in rows:
        price = r.get("price")
        if price is None:
            continue
        pool.append(DishSeed(id=int(r["id"]), name=str(r["name"]), price=Decimal(str(price))))
    return pool


def random_order_status() -> str:
    # 让看板更接近真实：已完成最多，取消最少
    statuses = ["COMPLETED", "DELIVERING", "PAID", "PENDING", "CANCELLED"]
    weights = [0.48, 0.18, 0.17, 0.12, 0.05]
    return random.choices(statuses, weights=weights, k=1)[0]


def random_order_time(days_span: int) -> dt.datetime:
    now = dt.datetime.now()
    days_ago = random.randint(0, max(days_span, 1) - 1)
    seconds = random.randint(0, 86399)
    return now - dt.timedelta(days=days_ago, seconds=seconds)


def build_order_no() -> str:
    return f"SIM{dt.datetime.now().strftime('%Y%m%d%H%M%S')}{random.randint(10000, 99999)}"


def create_mock_orders(conn, order_count: int, days_span: int, dry_run: bool) -> Tuple[int, int]:
    user_ids = load_user_ids(conn)
    dish_pool = load_dish_pool(conn)
    if not user_ids:
        raise RuntimeError("user 表没有可用用户（status=1），无法生成订单。")
    if len(dish_pool) < 3:
        raise RuntimeError("dish 表可用菜品太少（status=1），至少需要 3 条。")

    print(f"[INFO] 可用用户 {len(user_ids)}，可用菜品 {len(dish_pool)}")

    order_sql = """
    INSERT INTO orders
    (order_no, user_id, total_amount, status, address, phone, remark, create_time, update_time)
    VALUES
    (%s, %s, %s, %s, %s, %s, %s, %s, %s)
    """
    detail_sql = """
    INSERT INTO order_detail
    (order_id, dish_id, dish_name, price, quantity, amount, create_time)
    VALUES
    (%s, %s, %s, %s, %s, %s, %s)
    """
    dish_sales_sql = "UPDATE dish SET sales = sales + %s WHERE id = %s"

    success_orders = 0
    success_details = 0
    for _ in range(order_count):
        user_id = random.choice(user_ids)
        status = random_order_status()
        create_time = random_order_time(days_span)
        update_time = create_time + dt.timedelta(minutes=random.randint(1, 180))
        order_no = build_order_no()

        dish_count = random.randint(1, min(4, len(dish_pool)))
        selected = random.sample(dish_pool, dish_count)

        detail_rows = []
        total_amount = Decimal("0.00")
        for dish in selected:
            qty = random.randint(1, 3)
            amount = (dish.price * Decimal(qty)).quantize(Decimal("0.01"))
            total_amount += amount
            detail_rows.append((dish, qty, amount))

        address = f"示例地址{random.randint(1, 30)}号"
        phone = f"13{random.randint(100000000, 999999999)}"
        remark = random.choice(["少辣", "不要香菜", "尽快送达", "正常", "多放葱", ""])

        if dry_run:
            success_orders += 1
            success_details += len(detail_rows)
            continue

        with conn.cursor() as cur:
            cur.execute(
                order_sql,
                (
                    order_no,
                    user_id,
                    total_amount.quantize(Decimal("0.01")),
                    status,
                    address,
                    phone,
                    remark,
                    create_time,
                    update_time,
                ),
            )
            order_id = int(cur.lastrowid)

            for dish, qty, amount in detail_rows:
                cur.execute(
                    detail_sql,
                    (
                        order_id,
                        dish.id,
                        dish.name,
                        dish.price,
                        qty,
                        amount,
                        create_time,
                    ),
                )
                # 与订单创建逻辑一致：下单会增加销量（即使后续可能取消，展示更直观）
                cur.execute(dish_sales_sql, (qty, dish.id))

        success_orders += 1
        success_details += len(detail_rows)

    if not dry_run:
        conn.commit()

    return success_orders, success_details


def main():
    args = build_args()
    if args.min_price > args.max_price:
        raise ValueError("--min-price 不能大于 --max-price")

    print("[INFO] 开始连接数据库...")
    conn = get_db_connection(args)
    try:
        if args.normalize_desc_cn:
            if args.desc_limit <= 0:
                raise ValueError("--desc-limit 必须大于 0")
            normalize_dish_descriptions_to_cn(
                conn=conn,
                limit=args.desc_limit,
                dry_run=args.dry_run,
            )
            return

        if args.seed_orders:
            if args.order_count <= 0:
                raise ValueError("--order-count 必须大于 0")
            if args.days_span <= 0:
                raise ValueError("--days-span 必须大于 0")
            print("[INFO] 进入模拟订单生成模式...")
            orders, details = create_mock_orders(
                conn=conn,
                order_count=args.order_count,
                days_span=args.days_span,
                dry_run=args.dry_run,
            )
            if args.dry_run:
                print(f"[INFO] dry-run 预览完成：订单 {orders} 条，明细 {details} 条")
            else:
                print(f"[OK] 模拟订单写入完成：订单 {orders} 条，明细 {details} 条")
            return

        if args.translate_existing:
            update_english_names_to_chinese(
                conn=conn,
                limit=args.translate_limit,
                dry_run=args.dry_run,
            )
            return

        category_map = load_categories(conn)
        existing_names = load_existing_dish_names(conn)
        print(f"[INFO] 已有分类 {len(category_map)} 个，已有菜品 {len(existing_names)} 条")

        print("[INFO] 正在在线抓取菜谱数据...")
        raw_meals = fetch_all_meals()
        random.shuffle(raw_meals)
        print(f"[INFO] 抓取到原始菜谱 {len(raw_meals)} 条")

        records: List[DishRecord] = []
        seen_batch: Set[str] = set()
        for meal in raw_meals:
            if len(records) >= args.limit:
                break
            try:
                record = meal_to_record(meal, category_map, args.min_price, args.max_price)
            except Exception:
                continue
            key = record.name.strip().lower()
            if key in existing_names or key in seen_batch:
                continue
            seen_batch.add(key)
            records.append(record)

        if not records:
            print("[WARN] 没有可插入的新数据（可能全部重名）。")
            return

        print(f"[INFO] 计划写入 {len(records)} 条数据")
        if args.dry_run:
            print("[INFO] dry-run 模式，不执行写入。")
            return

        inserted = insert_records(conn, records)
        print(f"[OK] 写入完成，成功插入 {inserted} 条。")
    finally:
        conn.close()


if __name__ == "__main__":
    main()
