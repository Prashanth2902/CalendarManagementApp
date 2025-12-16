package view;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import model.testing.FakeAppendable;
import org.junit.Test;

/**
 * Tests for CalendarViewImpl.
 * Tests message rendering and exception handling.
 */
public class CalendarViewImplTest {

  @Test
  public void testRenderMessage() {
    StringBuilder output = new StringBuilder();
    CalendarViewImpl view = new CalendarViewImpl(output);

    view.renderMessage("Hello, World!");

    assertEquals("Hello, World!", output.toString());
  }

  @Test
  public void testRenderMultipleMessages() {
    StringBuilder output = new StringBuilder();
    CalendarViewImpl view = new CalendarViewImpl(output);

    view.renderMessage("First message\n");
    view.renderMessage("Second message\n");
    view.renderMessage("Third message\n");

    String result = output.toString();
    assertTrue(result.contains("First message"));
    assertTrue(result.contains("Second message"));
    assertTrue(result.contains("Third message"));
  }

  @Test
  public void testRenderEmptyMessage() {
    StringBuilder output = new StringBuilder();
    CalendarViewImpl view = new CalendarViewImpl(output);

    view.renderMessage("");

    assertEquals("", output.toString());
  }

  @Test
  public void testRenderMessageWithNewlines() {
    StringBuilder output = new StringBuilder();
    CalendarViewImpl view = new CalendarViewImpl(output);

    view.renderMessage("Line 1\nLine 2\nLine 3\n");

    assertEquals("Line 1\nLine 2\nLine 3\n", output.toString());
  }

  @Test
  public void testRenderLongMessage() {
    StringBuilder output = new StringBuilder();
    CalendarViewImpl view = new CalendarViewImpl(output);

    String longMessage = "This is a very long message that contains many words "
        + "and spans multiple lines when displayed in the terminal window.";
    view.renderMessage(longMessage);

    assertEquals(longMessage, output.toString());
  }

  @Test(expected = IllegalArgumentException.class)
  public void testConstructorWithNullAppendable() {
    new CalendarViewImpl(null);
    // Should throw IllegalArgumentException
  }

  @Test
  public void testConstructorValidatesNull() {
    try {
      new CalendarViewImpl(null);
      fail("Should throw IllegalArgumentException for null appendable");
    } catch (IllegalArgumentException e) {
      assertTrue(e.getMessage().contains("View cannot be null")
          || e.getMessage().contains("print stream cannot be null"));
    }
  }

  @Test(expected = IllegalStateException.class)
  public void testRenderMessageWithFakeAppendable() {
    CalendarViewImpl view = new CalendarViewImpl(new FakeAppendable());

    view.renderMessage("This will fail");
  }

  @Test
  public void testRenderMessageCatchesIoException() {
    CalendarViewImpl view = new CalendarViewImpl(new FakeAppendable());

    try {
      view.renderMessage("Test message");
      fail("Should throw IllegalStateException");
    } catch (IllegalStateException e) {
      assertTrue(e.getMessage().contains("Cannot write to output stream"));
    }
  }

  @Test
  public void testRenderMessageWithSpecialCharacters() {
    StringBuilder output = new StringBuilder();
    CalendarViewImpl view = new CalendarViewImpl(output);

    view.renderMessage("Special: @#$%^&*()_+-=[]{}|;':\"<>?,./");

    assertEquals("Special: @#$%^&*()_+-=[]{}|;':\"<>?,./", output.toString());
  }

  @Test
  public void testRenderMessageWithUnicode() {
    StringBuilder output = new StringBuilder();
    CalendarViewImpl view = new CalendarViewImpl(output);

    view.renderMessage("Unicode: 你好 🎉 café");

    assertEquals("Unicode: 你好 🎉 café", output.toString());
  }

  @Test
  public void testRenderMessageMultipleCallsAppend() {
    StringBuilder output = new StringBuilder();
    CalendarViewImpl view = new CalendarViewImpl(output);

    view.renderMessage("Part 1 ");
    view.renderMessage("Part 2 ");
    view.renderMessage("Part 3");

    assertEquals("Part 1 Part 2 Part 3", output.toString());
  }
}
