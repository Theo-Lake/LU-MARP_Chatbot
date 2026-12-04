import httpx
import asyncio
from bs4 import BeautifulSoup
from urllib.parse import urljoin


# The default source, ingested on start-up. Other URLs and uploaded PDFs are added through the API (see main.py).
URL = "https://www.lancaster.ac.uk/academic-standards-and-quality/regulations-and-policies/manual-of-academic-regulations-and-procedures/"

async def fetch_html(url):
    async with httpx.AsyncClient(
            follow_redirects=True,
            timeout=10.0
        ) as client:
        response = await client.get(url)
        response.raise_for_status()
        return response.text


def parse_pdf_links(html, base_url):
    soup = BeautifulSoup(html, "html.parser")

    pdf_links = {}
    for link in soup.find_all("a", href=True):
        if link["href"].lower().endswith(".pdf"):
            url = urljoin(base_url, link["href"])
            pdf_links.setdefault(url, {"title": link.get_text(strip=True), "url": url})

    return list(pdf_links.values())


if __name__ == "__main__":
    html = asyncio.run(fetch_html(URL))
    links = parse_pdf_links(html, URL)

    print(len(links))
    for link in links:
        print(link["title"], "-", link["url"])