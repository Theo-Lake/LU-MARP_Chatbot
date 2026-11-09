import asyncio
import httpx

from app.discovery import URL, fetch_html, parse_pdf_links


async def download_pdf(client, url):
    response = await client.get(url)
    response.raise_for_status()

    if not response.content.startswith(b"%PDF"):
        raise ValueError(f"Not a PDF: {url}")

    return response.content


async def download_all(links):
    async with httpx.AsyncClient(
        follow_redirects=True,
        timeout=30.0,
        limits=httpx.Limits(max_connections=5)
    ) as client:

        tasks = []

        for link in links:
            tasks.append(download_pdf(client, link["url"]))

        results = await asyncio.gather(
            *tasks,
            return_exceptions=True
        )

    downloaded = []
    failed = []

    for link, result in zip(links, results):
        if isinstance(result, Exception):
            failed.append({
                "title": link["title"],
                "url": link["url"],
                "error": str(result)
            })
        else:
            downloaded.append({
                "title": link["title"],
                "url": link["url"],
                "content": result
            })

    return downloaded, failed


async def main():
    html = await fetch_html(URL)
    links = parse_pdf_links(html, URL)

    downloaded, failed = await download_all(links)

    print(f"Downloaded: {len(downloaded)}, failed: {len(failed)}")

    for document in downloaded:
        print(document["title"], "-", len(document["content"]), "bytes")

    for document in failed:
        print("FAILED:", document["title"], "-", document["error"])


if __name__ == "__main__":
    asyncio.run(main())