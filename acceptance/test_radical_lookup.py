# region Looking up individual radicals
def test_looking_up_a_valid_radical_by_literal(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for "五"
    response = client.get("/api/v1/radical/五")

    # Then: The information on the radical "五" is returned
    assert response.status_code == 200
    assert response.json() == {
        "literal": "五",
        "strokeCount": 4,
        "numberOfKanji": 14,
        "kanjiWithStrokeCounts": {
            "五": 4,
            "伍": 6,
            "吾": 7,
            "悟": 10,
            "梧": 11,
            "語": 14,
            "唔": 10,
            "圄": 10,
            "寤": 14,
            "晤": 11,
            "牾": 11,
            "珸": 11,
            "衙": 13,
            "齬": 22,
        },
    }


def test_looking_up_an_invalid_radical_by_literal(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for "悟"
    response = client.get("/api/v1/radical/悟")

    # Then: The information that such a radical does not exist is returned
    assert response.status_code == 404
    assert response.content == b""
# endregion


# region Radical lists
def test_looking_up_the_first_radicals(client):
    # Given: The dictionary service is running with standard data

    # When: The user looks up the first 5 radicals
    response = client.get("/api/v1/radical/list", params={"limit": 5})

    # Then: 5 radicals are returned
    # And: Those with a lower stroke count come first.
    # And: For radicals with the same stroke count, those with more
    # associated kanji come first.
    # And: The user gets information on follow-up data.
    assert response.status_code == 200
    assert response.json() == {
        "pagination": {"currentOffset": 0, "limit": 5, "nextOffset": 5, "totalRecords": 12},
        "radicals": FIRST_FIVE_RADICALS,
    }


def test_looking_up_the_last_radicals(client):
    # Given: The dictionary service is running with standard data

    # When: The user looks up the last 4 radicals
    response = client.get("/api/v1/radical/list", params={"limit": 4, "offset": 8})

    # Then: 4 radicals are returned
    # And: Those with a lower stroke count come first.
    # And: For radicals with the same stroke count, those with more
    # associated kanji come first.
    # And: The user gets information that there are no further radicals.
    assert response.status_code == 200
    assert response.json() == {
        "pagination": {"currentOffset": 8, "limit": 4, "nextOffset": 12, "totalRecords": 12},
        "radicals": LAST_FOUR_RADICALS,
    }


def test_looking_up_all_radicals_in_batches(client):
    # Given: The dictionary service is running with standard data

    # When: The user looks up all radicals in three batches
    first_response = client.get("/api/v1/radical/list", params={"limit": 5})
    assert first_response.status_code == 200
    first_page = first_response.json()

    second_response = client.get(
        "/api/v1/radical/list",
        params={"limit": 5, "offset": first_page["pagination"]["nextOffset"]},
    )
    assert second_response.status_code == 200
    second_page = second_response.json()

    third_response = client.get(
        "/api/v1/radical/list",
        params={"limit": 5, "offset": second_page["pagination"]["nextOffset"]},
    )

    # Then: 5 radicals are returned for the first and second batch
    # And: The last batch contains the remaining 2 radicals and a signal
    # that there are no more radicals.
    assert third_response.status_code == 200
    assert first_page == {
        "pagination": {"currentOffset": 0, "limit": 5, "nextOffset": 5, "totalRecords": 12},
        "radicals": FIRST_FIVE_RADICALS,
    }
    assert second_page == {
        "pagination": {"currentOffset": 5, "limit": 5, "nextOffset": 10, "totalRecords": 12},
        "radicals": [
            {"literal": "谷", "strokeCount": 7, "numberOfKanji": 22},
            {"literal": "雨", "strokeCount": 8, "numberOfKanji": 65},
            {"literal": "食", "strokeCount": 9, "numberOfKanji": 47},
            *LAST_FOUR_RADICALS[:2],
        ],
    }
    assert third_response.json() == {
        "pagination": {"currentOffset": 10, "limit": 5, "nextOffset": 15, "totalRecords": 12},
        "radicals": LAST_FOUR_RADICALS[-2:],
    }


def test_looking_up_radicals_without_specifying_an_amount(client):
    # Given: The dictionary service is running with standard data

    # When: The user looks up radicals
    # And: They do not specify the amount of radicals they want to get
    response = client.get("/api/v1/radical/list")

    # Then: The information that this request cannot be satisfied is returned.
    assert response.status_code == 400
    assert response.content == b""
# endregion


# region Finding kanji by radicals
def test_looking_up_all_kanji_containing_a_radical(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for kanji containing the radical "五"
    response = client.get(
        "/api/v1/radical/kanji-containing-radicals",
        params={"literals": "五"},
    )

    # Then: The kanji containing the radical "五" are returned.
    # And: Kanji with a lower stroke count come first.
    # And: For kanji with the same stroke count, the more frequent kanji
    # comes first. Kanji without a frequency come last.
    # And: The user gets information about which radical they were
    # searching for.
    assert response.status_code == 200
    assert response.json() == {
        "radicals": ["五"],
        "kanji": [
            "五", "伍", "吾", "悟", "唔", "圄", "晤", "梧", "牾", "珸", "衙", "語", "寤", "齬",
        ],
    }


def test_looking_up_all_kanji_containing_multiple_radicals(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for kanji containing the radicals "歯" and
    # "五"
    response = client.get(
        "/api/v1/radical/kanji-containing-radicals",
        params=[("literals", "歯"), ("literals", "五")],
    )

    # Then: The kanji containing the radicals "歯" and "五" are returned
    # And: The user gets information about which radicals they were
    # searching for
    assert response.status_code == 200
    assert response.json() == {"radicals": ["歯", "五"], "kanji": ["齬"]}


def test_looking_up_all_kanji_containing_radicals_without_specifying_the_radicals(client):
    # Given: The dictionary service is running with standard data

    # When: The user searches for kanji containing radicals
    # And: They do not specify the radicals
    response = client.get("/api/v1/radical/kanji-containing-radicals")

    # Then: The information that this request cannot be satisfied is returned.
    assert response.status_code == 400
    assert response.content == b""
# endregion


# region Test data
FIRST_FIVE_RADICALS = [
    {"literal": "五", "strokeCount": 4, "numberOfKanji": 14},
    {"literal": "屯", "strokeCount": 4, "numberOfKanji": 9},
    {"literal": "穴", "strokeCount": 5, "numberOfKanji": 49},
    {"literal": "車", "strokeCount": 7, "numberOfKanji": 88},
    {"literal": "臣", "strokeCount": 7, "numberOfKanji": 41},
]

LAST_FOUR_RADICALS = [
    {"literal": "鳥", "strokeCount": 11, "numberOfKanji": 89},
    {"literal": "魚", "strokeCount": 11, "numberOfKanji": 81},
    {"literal": "歯", "strokeCount": 12, "numberOfKanji": 17},
    {"literal": "鼻", "strokeCount": 14, "numberOfKanji": 4},
]
# endregion
