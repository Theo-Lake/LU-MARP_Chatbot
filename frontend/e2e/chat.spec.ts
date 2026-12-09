import { test, expect, Page } from '@playwright/test';

async function createTestChat(page: Page){
    const title = `E2E test Chat ${Date.now()}`;

    await page.goto('/');
    await page.getByRole('button', {name: '+ new chat'}).click();

    const convo = page.getByPlaceholder('Name this conversation');
    await convo.fill(title);
    await convo.press('Enter');

    const sidebar = page.getByRole('navigation', {name: 'Past conversations'});

    return {title,sidebar};
}

test('createChat_withTitle_showsChatInSideBar', async ({page}) => {
    const {title,sidebar} = await createTestChat(page);
    // Asserting that title is in the sidebar, AKA it was saved.
    await expect(sidebar.getByRole('button', {name: title})).toBeVisible();
});

test('generate_sendMessage_returnsAiResponse', async ({page}) => {
    const {title,sidebar} = await createTestChat(page);
    
    // Clicking on the chat
    await sidebar.getByRole('button', { name: title }).click(); 

    // asking question on input bar
    const chat = page.getByLabel('Ask a question');
    await chat.fill("How much do I need to pass my modules?");

    // clicking send.
    await page.getByRole('button', { name: 'Send question' }).click();

    // getting AI response
    const answer = page.getByRole('article', { name: 'Assistant message' });

    // asserting a response was recieved and it worked.
    await expect(answer).toBeVisible({ timeout: 30_000 }); // (keep checking bubble for 30 seconds)
    await expect(answer).not.toBeEmpty();
    await expect(answer).not.toContainText('could not respond');
});

test('deleteChat_buttonIsPressed_chatDisappears', async ({page}) => {
    const {title,sidebar} = await createTestChat(page);

    // getting chat 
    const chat = sidebar.locator('app-past-convo').filter({ hasText: title });

    // clicking on delete chat button
    await chat.getByRole('button', { name: 'Delete conversation' }).click();

    // waiting to check if it disappeared
    await expect(chat).not.toBeVisible();

});



