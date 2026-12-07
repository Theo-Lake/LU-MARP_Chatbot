from app.titles import mentioned_titles, normalize

TITLES = ["8 frontend", "Academic Appeals", "Postgraduate Taught Assessment Regulations 2026-27", "AB"]


def test_normalize():
    assert normalize("8_Frontend.pdf?") == "8 frontend pdf"
    assert normalize("  Academic   Appeals ") == "academic appeals"


def test_a_named_document_is_found():
    assert mentioned_titles("what is the exercise in the 8 frontend file about?", TITLES) == ["8 frontend"]


def test_case_dashes_and_underscores_dont_matter():
    assert mentioned_titles("Summarise 8_Frontend", TITLES) == ["8 frontend"]
    assert mentioned_titles("what does academic-appeals say", TITLES) == ["Academic Appeals"]


def test_only_whole_words_match():
    assert mentioned_titles("is there a frontend exam?", TITLES) == []
    assert mentioned_titles("what about 18 frontend", TITLES) == []


def test_very_short_titles_are_ignored():
    assert mentioned_titles("ab ab ab", TITLES) == []


def test_no_title_means_normal_search():
    assert mentioned_titles("How many times can I resit?", TITLES) == []
