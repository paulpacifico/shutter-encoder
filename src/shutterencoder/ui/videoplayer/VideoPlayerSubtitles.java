/*******************************************************************************************
* Copyright (C) 2027 PACIFICO PAUL
*
* This program is free software; you can redistribute it and/or modify
* it under the terms of the GNU General Public License as published by
* the Free Software Foundation; either version 2 of the License, or
* (at your option) any later version.
*
* This program is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
* GNU General Public License for more details.
*
* You should have received a copy of the GNU General Public License along
* with this program; if not, write to the Free Software Foundation, Inc.,
* 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301 USA.
* 
********************************************************************************************/

package shutterencoder.ui.videoplayer;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JComponent;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import javax.swing.text.JTextComponent;

import shutterencoder.functions.settings.Timecode;
import shutterencoder.ui.main.Main;
import shutterencoder.utils.Utils;

/** Draws the cues of an .srt or .vtt file as full-height rounded blocks over the waveform, they can be selected, edited, moved, resized, added and removed. */
public final class VideoPlayerSubtitles {

	private enum Format { SRT, VTT }

	private static final class Cue {
		double in, out; // seconds
		final String raw, text, extra; // raw and extra are written back untouched
		String lead = "", id; // blocks or lines before the cue, identifier of a VTT cue

		Cue(double in, double out, String raw, String extra) {
			this.in = in; this.out = out; this.raw = raw; this.extra = extra;
			this.text = display(raw);
		}

		/** Same cue with another text. */
		Cue withText(String raw) {
			Cue cue = new Cue(in, out, raw, extra);
			cue.lead = lead; cue.id = id;
			return cue;
		}
	}

	private static final Pattern TIMES = Pattern.compile(
			"(\\d+):(\\d{2}):(\\d{2})[,.](\\d{3})\\s*-->\\s*(\\d+):(\\d{2}):(\\d{2})[,.](\\d{3})");

	// Hours are optional in WebVTT, what follows the times are the cue settings
	private static final Pattern VTT_TIMES = Pattern.compile(
			"(?:(\\d+):)?(\\d{2}):(\\d{2})\\.(\\d{3})\\s*-->\\s*(?:(\\d+):)?(\\d{2}):(\\d{2})\\.(\\d{3})(.*)");

	private static final Color FILL = new Color(Utils.c25.getRed(), Utils.c25.getGreen(), Utils.c25.getBlue(), 100);

	private static List<Cue> cues = new ArrayList<>();
	private static File loadedFile;
	private static long loadedStamp;

	private static String content;
	private static Format format = Format.SRT;

	// What surrounds the cues in the file: header, notes after the last cue
	private static String header = "", footer = "";

	private static Charset charset;

	// Geometry of the last paint, 0 when the subtitles are not displayed
	private static double pixelsPerSecond, frameRate, duration;

	// Size of the waveform and its total frames, to convert a time to a position like the playhead does
	private static double waveformWidth, waveformFrames;

	private static final int GRAB = 5; // pixels around an edge
	private static final int GRIP = 4; // height of the strip used to move a subtitle
	private static final int GRIP_HIT = GRIP + 4; // the zone where the move cursor shows, larger than the strip
	private static final int MOVE_THRESHOLD = 4; // pixels before a click becomes a move
	private static final double MIN_DURATION = 0.1; // seconds
	private static final double NEW_DURATION = 2; // seconds
	private static final int HISTORY_SIZE = 100;

	// Last clicked subtitle, the start of a range, and everything selected
	private static Cue selected;
	private static final Set<Cue> selection = new LinkedHashSet<>();
	private static boolean collapseOnRelease;

	// Subtitles moved together, with their times at the start of the drag
	private static List<Cue> dragged = new ArrayList<>();
	private static double[] startIn = new double[0], startOut = new double[0];
	private static double primaryIn, deltaMin, deltaMax;

	// Edge under the mouse or being dragged
	private static Cue activeCue;

	// Subtitle whose strip is under the mouse
	private static Cue gripCue;
	private static boolean activeIn, resizing;

	// Block being moved
	private static boolean moveArmed, moving;
	private static int pressX;

	// Double click waiting for the mouse release
	private static boolean editArmed;

	// Values at the start of a drag
	private static double originalIn, originalOut, minTime, maxTime;

	// Previous and next versions of the file
	private static final Deque<String> undoStack = new ArrayDeque<>();
	private static final Deque<String> redoStack = new ArrayDeque<>();

	private VideoPlayerSubtitles() {}

	/** Parses the file only when it is new or has been modified. */
	private static void load(File file) {
		long stamp = file.lastModified();
		if (file.equals(loadedFile) && stamp == loadedStamp)
			return;

		// The history only applies to the version of the file it was made from
		undoStack.clear();
		redoStack.clear();
		clearSelection();

		loadedFile = file;
		loadedStamp = stamp;
		content = "";
		cues = new ArrayList<>();
		format = formatOf(file);

		if (file.isFile() == false)
			return;

		try {
			byte[] bytes = Files.readAllBytes(file.toPath());
			boolean utf16 = bytes.length > 1 && ((bytes[0] & 0xFF) == 0xFF && (bytes[1] & 0xFF) == 0xFE || (bytes[0] & 0xFF) == 0xFE && (bytes[1] & 0xFF) == 0xFF);
			if (utf16) {
				charset = StandardCharsets.UTF_16;
				content = new String(bytes, charset);
			} else try {
				charset = StandardCharsets.UTF_8;
				content = charset.newDecoder().decode(java.nio.ByteBuffer.wrap(bytes)).toString();
			} catch (CharacterCodingException e) {
				charset = Charset.forName("windows-1252");
				content = new String(bytes, charset);
			}
			cues = parse(content);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	private static Format formatOf(File file) {
		String name = file.getName().toLowerCase();
		return name.endsWith(".vtt") ? Format.VTT : Format.SRT;
	}

	public static boolean isSupported(File file) {
		String name = file.getName().toLowerCase();
		return name.endsWith(".srt") || name.endsWith(".vtt");
	}

	private static List<Cue> parse(String content) {
		header = footer = "";

		switch (format) {
			case VTT: return parseVtt(content);
			default: return parseSrt(content);
		}
	}

	private static List<Cue> parseSrt(String content) {
		List<Cue> result = new ArrayList<>();
		List<int[]> positions = new ArrayList<>();
		List<double[]> times = new ArrayList<>();

		Matcher m = TIMES.matcher(content);
		while (m.find()) {
			positions.add(new int[] { m.start(), m.end() });
			times.add(new double[] { seconds(m, 1), seconds(m, 5) });
		}

		for (int i = 0; i < positions.size(); i++) {
			boolean last = i == positions.size() - 1;
			String block = content.substring(positions.get(i)[1], last ? content.length() : positions.get(i + 1)[0]);

			// Remove the number of the next subtitle
			if (last == false)
				block = block.replaceFirst("\\R[ \t]*\\d+[ \t]*\\R[ \t]*$", "");

			// The first line is what follows the timing
			String[] parts = block.split("\\R", 2);
			String raw = parts.length > 1 ? parts[1].replaceFirst("\\s+$", "") : "";

			result.add(new Cue(times.get(i)[0], times.get(i)[1], raw, parts[0]));
		}
		return result;
	}

	private static List<Cue> parseVtt(String content) {
		List<Cue> result = new ArrayList<>();
		String eol = newLine();
		StringBuilder others = new StringBuilder(); // notes, styles and regions

		for (String block : content.replace("\uFEFF", "").split("(?>\\R)(?:[ \\t]*(?>\\R))+")) {
			if (block.trim().isEmpty())
				continue;

			String[] lines = block.split("\\R");
			int timing = -1;
			Matcher m = null;
			for (int i = 0; i < Math.min(2, lines.length) && timing < 0; i++) {
				m = VTT_TIMES.matcher(lines[i]);
				if (m.matches())
					timing = i;
			}

			if (timing < 0) {
				others.append(block).append(eol).append(eol);
				continue;
			}

			// Everything before the first cue is the header
			if (result.isEmpty() && header.isEmpty()) {
				header = others.toString();
				others.setLength(0);
			}

			String raw = String.join(eol, Arrays.copyOfRange(lines, timing + 1, lines.length));
			Cue cue = new Cue(vttSeconds(m, 1), vttSeconds(m, 5), raw, m.group(9));
			cue.id = timing == 1 ? lines[0] : null;
			cue.lead = others.toString();
			others.setLength(0);
			result.add(cue);
		}

		if (result.isEmpty())
			header = others.toString();
		footer = others.toString();

		return result;
	}

	private static double vttSeconds(Matcher m, int g) {
		return (m.group(g) == null ? 0 : Integer.parseInt(m.group(g))) * 3600 + Integer.parseInt(m.group(g + 1)) * 60
				+ Integer.parseInt(m.group(g + 2)) + Integer.parseInt(m.group(g + 3)) / 1000.0;
	}

	/** What is shown in the box: no tags, real line breaks. */
	private static String display(String raw) {
		return raw.replaceAll("<[^>]*>|\\{\\\\[^}]*\\}", "").replaceAll("(\\R\\s*)+", "\n").trim();
	}

	private static double seconds(Matcher m, int g) {
		return Integer.parseInt(m.group(g)) * 3600 + Integer.parseInt(m.group(g + 1)) * 60
				+ Integer.parseInt(m.group(g + 2)) + Integer.parseInt(m.group(g + 3)) / 1000.0;
	}

	/** Call at the start of each waveform paint, so hidden subtitles cannot be edited. */
	public static void reset() {
		pixelsPerSecond = 0;
	}

	public static void paint(Graphics2D g, File file, int width, int height, double fps, double totalFrames) {
		if (file == null || fps <= 0 || totalFrames <= 0 || isSupported(file) == false)
			return;

		load(file);

		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
		g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		g2.setStroke(new BasicStroke(0.7f));

		// Use the look and feel font (the system font with FlatLaf)
		Font base = UIManager.getFont("Label.font");
		if (base == null)
			base = new Font("SansSerif", Font.PLAIN, 12);
		g2.setFont(base.deriveFont(Font.PLAIN, 11f));

		FontMetrics metrics = g2.getFontMetrics();
		Rectangle visible = g2.getClipBounds();
		pixelsPerSecond = width * fps / totalFrames;
		waveformWidth = width;
		waveformFrames = totalFrames;
		frameRate = fps;
		duration = totalFrames / fps;
		int maxLines = Math.max(1, (height - 3 - GRIP) / metrics.getHeight());

		for (Cue cue : cues) {
			double x = timeToX(cue.in);
			double w = Math.max(1, timeToX(cue.out) - x);

			// Skip what is off screen, important when zoomed
			if (visible != null && (x + w < visible.x || x > visible.x + visible.width))
				continue;

			// 1px gap between consecutive blocks
			RoundRectangle2D box = new RoundRectangle2D.Double(x + 0.5, 1.5, Math.max(1, w - 1), height - 4, 8, 8);
			g2.setColor(FILL);
			g2.fill(box);

			drawGrip(g2, box, cue == gripCue);

			// Text only when the block is wide enough to read
			if (w > 24)
				drawText(g2, cue.text.split("\n"), x, w, height, maxLines);

			if (selection.contains(cue)) {
				g2.setColor(Color.WHITE);
				g2.draw(box);
			}

			// Handle on the edge which can be dragged
			if (cue == activeCue) {
				g2.setColor(Color.WHITE);
				g2.fillRoundRect((int) (activeIn ? x + 1 : x + w - 3), 4, 2, height - 9, 2, 2);
			}
		}
		g2.dispose();
	}

	/** Strip at the top of a subtitle, the only place to grab it to move it. */
	private static void drawGrip(Graphics2D g2, RoundRectangle2D box, boolean hovered) {
		Area grip = new Area(box);
		grip.intersect(new Area(new Rectangle2D.Double(box.getX(), box.getY(), box.getWidth(), GRIP + 0.5)));

		Object prevStrokeControl = g2.getRenderingHint(RenderingHints.KEY_STROKE_CONTROL);
		g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_NORMALIZE);

		g2.setColor(new Color(255, 255, 255, hovered ? 225 : 24));
		g2.fill(grip);

		if (prevStrokeControl != null)
			g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, prevStrokeControl);
	}


	/** Draws the text from the top left, wrapped on as many lines as the block can hold. */
	private static void drawText(Graphics2D g2, String[] lines, double x, double width, int height, int maxLines) {
		FontMetrics metrics = g2.getFontMetrics();
		int available = (int) width - 10;
		List<String> wrapped = wrap(lines, metrics, available, maxLines);

		float textX = (float) x + 5;
		float y = GRIP + 2 + metrics.getAscent();

		for (String line : wrapped) {
			g2.setColor(Color.WHITE);
			g2.drawString(line, textX, y);
			y += metrics.getHeight();
		}
	}

	/** Word wraps the lines and ends the last visible one with an ellipsis if text is left over. */
	private static List<String> wrap(String[] lines, FontMetrics metrics, int available, int maxLines) {
		List<String> result = new ArrayList<>();

		for (String source : lines) {
			String current = "";
			for (String word : source.split(" ")) {
				String candidate = current.isEmpty() ? word : current + " " + word;
				if (metrics.stringWidth(candidate) <= available) {
					current = candidate;
					continue;
				}
				if (current.isEmpty() == false)
					result.add(current);
				current = word;

				// A single word wider than the block is split
				while (current.length() > 1 && metrics.stringWidth(current) > available) {
					int end = current.length() - 1;
					while (end > 1 && metrics.stringWidth(current.substring(0, end)) > available)
						end--;
					result.add(current.substring(0, end));
					current = current.substring(end);
				}
			}
			if (current.isEmpty() == false)
				result.add(current);

			// No need to wrap what cannot be shown
			if (result.size() > maxLines)
				break;
		}

		if (result.size() > maxLines) {
			String last = result.get(maxLines - 1);
			while (last.isEmpty() == false && metrics.stringWidth(last + "\u2026") > available)
				last = last.substring(0, last.length() - 1);
			result = new ArrayList<>(result.subList(0, maxLines));
			result.set(maxLines - 1, last + "\u2026");
		}
		return result;
	}

	/** Returns true when the mouse is over an edge, the caller must then leave the cursor as it is. */
	public static boolean mouseMoved(MouseEvent e) {
		Cue previous = activeCue;
		Cue previousGrip = gripCue;
		boolean previousIn = activeIn;
		findEdge(e.getX());

		// The strip, unless an edge is closer
		gripCue = null;
		if (activeCue == null && pixelsPerSecond > 0 && e.getY() <= GRIP_HIT)
			gripCue = cueAt(xToTime(e.getX()));

		JComponent component = (JComponent) e.getComponent();
		if (activeCue != null && VideoPlayerUI.mouseIsPressed == false)
			component.setCursor(Cursor.getPredefinedCursor(activeIn ? Cursor.W_RESIZE_CURSOR : Cursor.E_RESIZE_CURSOR));
		else if (gripCue != null && VideoPlayerUI.mouseIsPressed == false)
			component.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		else if (previous != null || previousGrip != null)
			component.setCursor(Cursor.getDefaultCursor());

		if (previous != activeCue || previousIn != activeIn || previousGrip != gripCue)
			component.repaint();

		return activeCue != null || gripCue != null;
	}

	/** Returns true for an edge or a double click, a single click on a block selects it and still moves the playhead. */
	public static boolean mousePressed(MouseEvent e) {
		if (showPopup(e))
			return true;

		if (SwingUtilities.isLeftMouseButton(e) == false)
			return resizing;

		JComponent component = (JComponent) e.getComponent();
		moveArmed = moving = editArmed = false;
		findEdge(e.getX());

		// Double click on a block or its edge: edit the text on release
		if (e.getClickCount() == 2 && pixelsPerSecond > 0) {
			Cue clicked = activeCue != null ? activeCue : cueAt(xToTime(e.getX()));
			if (clicked != null) {
				select(clicked);
				editArmed = true;
				component.repaint();
				return true;
			}
		}

		boolean menuKey = (e.getModifiersEx() & Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()) != 0;
		boolean shift = e.isShiftDown();

		if (activeCue != null) {
			// Grabbing the edge of a selected subtitle keeps the selection
			if (selection.contains(activeCue) == false)
				select(activeCue);

			selected = activeCue;
			resizing = true;
		} else {
			Cue clicked = pixelsPerSecond > 0 ? cueAt(xToTime(e.getX())) : null;
			boolean onGrip = clicked != null && e.getY() <= GRIP_HIT;

			if (clicked == null) {
				// Click in an empty place, a modifier keeps what is selected
				if (menuKey == false && shift == false)
					deselect();
			} else if (shift && selected != null) {
				selectRange(clicked, menuKey);
			} else if (menuKey) {
				toggle(clicked);
			} else if (onGrip && selection.contains(clicked)) {
				// Strip of a subtitle in a group: it stays selected for a move, a simple click then selects only this one
				selected = clicked;
				collapseOnRelease = true;
			} else {
				select(clicked);
			}

			// Only the strip moves subtitles, the rest of the block moves the playhead. A resize cursor means that an in or out mark is grabbed
			int cursor = component.getCursor().getType();
			moveArmed = onGrip && selection.contains(clicked) && menuKey == false && shift == false
					&& cursor != Cursor.W_RESIZE_CURSOR && cursor != Cursor.E_RESIZE_CURSOR;

			if (moveArmed)
				startMove(clicked);
		}

		if (selection.isEmpty() == false) {
			pressX = e.getX();
			component.requestFocusInWindow(); // for Enter and Delete

			if (resizing)
				startDrag(activeCue);
		}
		component.repaint();
		return resizing;
	}

	private static void select(Cue cue) {
		selected = cue;
		selection.clear();
		selection.add(cue);
	}

	private static void deselect() {
		selected = null;
		selection.clear();
	}

	/** Adds or removes one subtitle from the selection. */
	private static void toggle(Cue cue) {
		if (selection.remove(cue)) {
			selected = selection.isEmpty() ? null : selection.iterator().next();
		} else {
			selection.add(cue);
			selected = cue;
		}
	}

	/** Selects everything between the last clicked subtitle and this one, the previous selection is kept with Ctrl/Cmd. */
	private static void selectRange(Cue to, boolean keepSelection) {
		int from = cues.indexOf(selected);
		int end = cues.indexOf(to);

		if (from < 0 || end < 0) {
			select(to);
			return;
		}

		if (keepSelection == false)
			selection.clear();

		for (int i = Math.min(from, end); i <= Math.max(from, end); i++)
			selection.add(cues.get(i));
	}

	/** Stores the times and how far the whole selection can move before touching a subtitle that is not selected. */
	private static void startMove(Cue primary) {
		dragged = new ArrayList<>(selection);
		startIn = new double[dragged.size()];
		startOut = new double[dragged.size()];
		primaryIn = primary.in;
		deltaMin = Double.NEGATIVE_INFINITY;
		deltaMax = Double.POSITIVE_INFINITY;

		for (int i = 0; i < dragged.size(); i++) {
			Cue cue = dragged.get(i);
			startIn[i] = cue.in;
			startOut[i] = cue.out;

			double min = 0, max = duration;
			for (Cue other : cues) {
				if (selection.contains(other))
					continue;
				if (other.out <= cue.in + 0.001)
					min = Math.max(min, other.out);
				if (other.in >= cue.out - 0.001)
					max = Math.min(max, other.in);
			}
			deltaMin = Math.max(deltaMin, min - cue.in);
			deltaMax = Math.min(deltaMax, max - cue.out);
		}
	}

	/** Stores the limits given by the neighbours and the media. */
	private static void startDrag(Cue dragged) {
		originalIn = dragged.in;
		originalOut = dragged.out;
		minTime = 0;
		maxTime = duration;

		for (Cue other : cues) {
			if (other == dragged)
				continue;
			if (other.out <= dragged.in + 0.001)
				minTime = Math.max(minTime, other.out);
			if (other.in >= dragged.out - 0.001)
				maxTime = Math.min(maxTime, other.in);
		}
	}

	public static boolean mouseDragged(MouseEvent e) {
		if (editArmed)
			return true;

		if (moveArmed && Math.abs(e.getX() - pressX) > MOVE_THRESHOLD) {
			moveArmed = false;
			moving = true;
			collapseOnRelease = false;
			e.getComponent().setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
		}

		if (resizing == false && moving == false)
			return false;

		if (resizing) {
			double time = snap(xToTime(e.getX()));
			if (activeIn)
				activeCue.in = Math.max(minTime, Math.min(originalOut - MIN_DURATION, time));
			else
				activeCue.out = Math.max(originalIn + MIN_DURATION, Math.min(maxTime, time));
		} else {
			double delta = snap(xToTime(timeToX(primaryIn) + e.getX() - pressX)) - primaryIn;
			delta = Math.max(deltaMin, Math.min(deltaMax, delta));

			for (int i = 0; i < dragged.size(); i++) {
				dragged.get(i).in = startIn[i] + delta;
				dragged.get(i).out = startOut[i] + delta;
			}
		}

		JComponent component = (JComponent) e.getComponent();
		component.scrollRectToVisible(new Rectangle(e.getX(), 0, 1, 1));
		component.repaint();
		return true;
	}

	/** Returns true when a resize or a text edit ends, after a move the caller must still handle the release. */
	public static boolean mouseReleased(MouseEvent e) {
		if (showPopup(e))
			return true;

		if (SwingUtilities.isLeftMouseButton(e) == false)
			return resizing;

		if (editArmed) {
			editArmed = false;
			edit();
			e.getComponent().requestFocusInWindow();
			e.getComponent().repaint();
			return true;
		}

		boolean wasResizing = resizing;

		boolean changed = false;
		if (resizing)
			changed = activeCue.in != originalIn || activeCue.out != originalOut;
		else if (moving)
			for (int i = 0; i < dragged.size(); i++)
				changed |= dragged.get(i).in != startIn[i] || dragged.get(i).out != startOut[i];

		if (changed)
			commit();
		else if (collapseOnRelease && selected != null)
			select(selected); // simple click on a group: only this subtitle stays selected

		collapseOnRelease = resizing = moving = moveArmed = false;
		dragged.clear();
		return wasResizing;
	}

	/** Enter adds, Delete removes, Cmd/Ctrl+Z undoes, with Shift redoes. Returns true when the key is used. */
	public static boolean keyPressed(KeyEvent e, double playhead) {
		// Not displayed, or the user is typing in a field
		if (pixelsPerSecond <= 0 || loadedFile == null || e.getComponent() instanceof JTextComponent)
			return false;

		boolean menuKey = (e.getModifiersEx() & Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()) != 0;
		boolean used = false;

		switch (e.getKeyCode()) {
			case KeyEvent.VK_ENTER:
				add(playhead);
				used = true;
				break;
			case KeyEvent.VK_DELETE:
			case KeyEvent.VK_BACK_SPACE:
				if (selection.isEmpty() == false && cues.size() > 1) {
					deleteCues(selection);
					used = true;
				}
				break;
			case KeyEvent.VK_Z:
				if (menuKey)
					used = e.isShiftDown() ? restore(redoStack, undoStack) : restore(undoStack, redoStack);
				break;
		}

		if (used)
			e.getComponent().repaint();

		return used;
	}

	/** Right click menu, returns true when it is shown. The system decides on press or release. */
	private static boolean showPopup(MouseEvent e) {
		if (e.isPopupTrigger() == false || pixelsPerSecond <= 0 || loadedFile == null)
			return false;

		JComponent component = (JComponent) e.getComponent();
		double time = xToTime(e.getX());

		Cue clicked = cueAt(time);
		JMenuItem item;
		JMenuItem delete = null;

		if (clicked != null) {
			// A right click in a selection keeps it, otherwise only this subtitle is selected
			if (selection.contains(clicked) == false)
				select(clicked);
			component.repaint();

			Set<Cue> targets = new LinkedHashSet<>(selection);

			// The text of several subtitles cannot be edited at once
			item = null;
			if (targets.size() == 1) {
				selected = clicked;
				item = new JMenuItem(Main.language.getProperty("btnModify"));
				item.addActionListener(a -> {
					int index = cues.indexOf(clicked);
					edit();
					component.requestFocusInWindow();
					component.repaint();

					if (index >= 0 && cues.get(index) != clicked && Main.caseAddSubtitles.isSelected())
						VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame); // refresh the preview
				});
			}

			delete = new JMenuItem(Main.language.getProperty("btnDelete") + (targets.size() > 1 ? " (" + targets.size() + ")" : ""));
			delete.addActionListener(a -> {
				deleteCues(targets);
				component.requestFocusInWindow();
				component.repaint();

				if (Main.caseAddSubtitles.isSelected())
					VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame); // refresh the preview
			});
		} else {
			item = new JMenuItem(Main.language.getProperty("btnAdd"));
			item.addActionListener(a -> {
				int count = cues.size();
				add(time);
				component.requestFocusInWindow();
				component.repaint();

				if (cues.size() != count && Main.caseAddSubtitles.isSelected())
					VideoPlayerCore.playerSetTime(VideoPlayerCore.playerCurrentFrame); // refresh the preview
			});
		}

		JPopupMenu menu = new JPopupMenu();
		if (item != null)
			menu.add(item);
		if (delete != null)
			menu.add(delete);
		menu.show(component, e.getX(), e.getY());
		return true;
	}

	private static void add(double playhead) {
		double in = snap(playhead);

		// No overlap: select the subtitle already there
		Cue existing = cueAt(in);
		if (existing != null) {
			select(existing);
			return;
		}

		double out = Math.min(in + NEW_DURATION, duration);
		int index = 0;
		for (Cue cue : cues) {
			if (cue.in > in) {
				out = Math.min(out, cue.in);
				break;
			}
			index++;
		}
		if (out - in < MIN_DURATION)
			return;

		String text = askText(Main.language.getProperty("btnAdd"), "");
		if (text == null)
			return;

		Cue added = new Cue(in, out, store(text), "");
		cues.add(index, added);
		select(added);
		commit();
	}

	private static void edit() {
		Cue cue = selected;
		if (cue == null)
			return;

		// The raw text is shown so that tags like <i> are kept
		String current = cue.raw.replaceAll("\\R", "\n");
		String text = askText(Main.language.getProperty("btnModify"), current);
		int index = cues.indexOf(cue);

		if (text == null || index < 0 || text.equals(current))
			return;

		Cue edited = cue.withText(store(text));
		cues.set(index, edited);
		select(edited);
		commit();
	}
	
	/** Returns null when cancelled or left empty. */
	private static String askText(String title, String current) {
		JTextArea area = new JTextArea(current, 3, 30);
		area.setLineWrap(true);
		area.setWrapStyleWord(true);

		area.addAncestorListener(new AncestorListener() {
			@Override
			public void ancestorAdded(AncestorEvent event) {
				SwingUtilities.invokeLater(() -> {
					area.requestFocusInWindow();
					area.selectAll();
				});
				area.removeAncestorListener(this);
			}

			@Override
			public void ancestorRemoved(AncestorEvent event) {}

			@Override
			public void ancestorMoved(AncestorEvent event) {}
		});

		int answer = JOptionPane.showConfirmDialog(
				Main.frame,
				new JScrollPane(area),
				title,
				JOptionPane.OK_CANCEL_OPTION,
				JOptionPane.PLAIN_MESSAGE
		);

		// Blank lines would split the subtitle
		String text = area.getText().trim().replaceAll("(\\R\\s*)+", "\n");
		return answer == JOptionPane.OK_OPTION && !text.isEmpty() ? text : null;
	}

	/** Line breaks as the format writes them. */
	private static String store(String text) {
		return text.replace("\n", newLine());
	}

	private static Cue cueAt(double time) {
		for (Cue cue : cues) {
			if (time >= cue.in && time < cue.out)
				return cue;
		}
		return null;
	}

	/**
	 * Position in the waveform of a time. The playhead converts the frames of NTSC non drop frame files
	 * (23.98, 29.97, 59.94) with Timecode.setNTSCtimecode, the subtitles must do the same to sit under it.
	 */
	private static double timeToX(double time) {
		double frame = firstFrame(time);

		if (Timecode.isNonDropFrame())
			frame = Timecode.setNTSCtimecode(frame);

		return waveformWidth * frame / waveformFrames;
	}

	/**
	 * First frame that is shown at or after this time. A subtitle starts on the first frame whose time reaches
	 * its start, so 100 ms at 23.976 fps (2.4 frames) starts on frame 3 and not on frame 2.
	 * The 10 microseconds are the same margin as in the preview, ffmpeg cuts the time of a frame to the
	 * millisecond with a floating point calculation that can fall just below a whole millisecond.
	 */
	private static double firstFrame(double time) {
		return Math.ceil((time - 0.00001) * frameRate - 1e-9);
	}

	/** Time of a position in the waveform, the opposite of timeToX. */
	private static double xToTime(double x) {
		double frame = x / waveformWidth * waveformFrames;

		if (Timecode.isNonDropFrame()) {
			// getNTSCtimecode is not the exact opposite of setNTSCtimecode, so the neighbouring frames are checked
			double estimate = Timecode.getNTSCtimecode(frame);
			double position = Math.round(frame); // nearest frame, a position between two frames goes to the closest
			frame = estimate;

			for (double candidate : new double[] { estimate, estimate - 1, estimate + 1, estimate - 2, estimate + 2 }) {
				if (Timecode.setNTSCtimecode(candidate) == position) {
					frame = candidate;
					break;
				}
			}
		}

		return frame / frameRate;
	}

	private static double snap(double time) {
		return Math.round(time * frameRate) / frameRate;
	}

	private static void clearSelection() {
		deselect();
		activeCue = gripCue = null;
		collapseOnRelease = resizing = moving = moveArmed = false;
	}

	private static void deleteCues(Set<Cue> targets) {
		cues.removeAll(targets);
		clearSelection();
		commit();
	}

	/** Finds the closest edge, when two blocks touch the side of the mouse decides. */
	private static void findEdge(int mouseX) {
		activeCue = null;
		if (pixelsPerSecond <= 0)
			return;

		double best = GRAB + 1;
		for (Cue cue : cues) {
			double in = timeToX(cue.in);
			double out = timeToX(cue.out);
			boolean inside = mouseX >= in && mouseX <= out;

			for (boolean isIn : new boolean[] { true, false }) {
				double distance = Math.abs(mouseX - (isIn ? in : out));
				double score = distance + (inside ? 0 : 0.5);

				if (distance <= GRAB && score < best) {
					best = score;
					activeCue = cue;
					activeIn = isIn;
				}
			}
		}
	}

	private static String newLine() {
		return content.contains("\r\n") ? "\r\n" : "\n";
	}

	/** Builds the file from the subtitles, SRT is numbered again from 1. */
	private static String serialize() {
		String eol = newLine();
		StringBuilder builder = new StringBuilder(content.startsWith("\uFEFF") ? "\uFEFF" : "");
		int number = 1;

		if (format == Format.VTT && header.isEmpty())
			builder.append("WEBVTT").append(eol).append(eol);
		else
			builder.append(header);

		for (Cue cue : cues) {
			builder.append(cue.lead);

			if (format == Format.SRT)
				builder.append(number++).append(eol);
			else if (cue.id != null)
				builder.append(cue.id).append(eol);

			builder.append(timestamp(cue.in)).append(" --> ").append(timestamp(cue.out)).append(cue.extra).append(eol);
			builder.append(cue.raw).append(eol).append(eol);
		}
		return builder.append(footer).toString();
	}

	/** Saves the current subtitles and keeps the previous version for undo. */
	private static void commit() {
		String previous = content;

		if (write(serialize())) {
			undoStack.push(previous);
			if (undoStack.size() > HISTORY_SIZE)
				undoStack.removeLast();
			redoStack.clear();
		}
	}

	private static boolean restore(Deque<String> from, Deque<String> to) {
		if (from.isEmpty())
			return false;

		String current = content;
		if (write(from.peek())) {
			from.pop();
			to.push(current);
			cues = parse(content);
			clearSelection();
		}
		return true;
	}

	private static boolean write(String updated) {
		File file = loadedFile;

		// Modified by another program since loading: reload instead of overwriting
		if (file.lastModified() != loadedStamp) {
			loadedFile = null;
			return false;
		}

		// A new character may not exist in the original encoding
		if (charset.newEncoder().canEncode(updated) == false)
			charset = StandardCharsets.UTF_8;

		try {
			File temp = new File(file.getPath() + ".tmp");
			Files.write(temp.toPath(), updated.getBytes(charset));
			Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);

			content = updated;
			loadedStamp = file.lastModified();
			return true;
		} catch (IOException e) {
			e.printStackTrace();
			loadedFile = null; // reload what is really on disk
			return false;
		}
	}

	private static String timestamp(double seconds) {
		// Rounded down to the millisecond, so a subtitle never starts after the frame it belongs to.
		// The tiny margin stops values like 1.001 * 1000 = 1000.9999999 from being cut to 1000.
		long ms = (long) Math.floor(Math.max(0, seconds) * 1000 + 1e-6);
		return String.format(Locale.ROOT, "%02d:%02d:%02d" + (format == Format.VTT ? "." : ",") + "%03d",
				ms / 3600000, ms / 60000 % 60, ms / 1000 % 60, ms % 1000);
	}
}