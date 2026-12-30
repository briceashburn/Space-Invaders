package SpaceAdventure3398;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.StandardCopyOption;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Scoreboard
{
	private static final int MAX_SCORES = 10;

	private final Path filePath;
	private long currentScore;
	private final List<ScoreLine> topScores = new ArrayList<>();

	private record ScoreLine(long score, String name) {}

	public Scoreboard()
	{
		this(defaultScoreFile(), Path.of("topScores.txt"));
	}

	static Path defaultScoreFile()
	{
		return Path.of(System.getProperty("user.home"), ".space-adventure-3398", "topScores.txt");
	}

	Scoreboard(Path filePath)
	{
		this(filePath, null);
	}

	private Scoreboard(Path filePath, Path legacyFile)
	{
		this.filePath = Objects.requireNonNull(filePath, "filePath");
		currentScore = 0;
		resetTopScores();
		if (legacyFile != null)
		{
			migrateLegacyScoreFile(legacyFile, filePath);
		}
		readFile();
	}

	static void migrateLegacyScoreFile(Path legacyFile, Path destination)
	{
		try
		{
			if (Files.exists(destination) || !Files.isRegularFile(legacyFile)
				|| legacyFile.toAbsolutePath().normalize().equals(destination.toAbsolutePath().normalize()))
			{
				return;
			}
			Path parent = destination.toAbsolutePath().getParent();
			if (parent != null)
			{
				Files.createDirectories(parent);
			}
			Files.copy(legacyFile, destination, StandardCopyOption.COPY_ATTRIBUTES);
		}
		catch (IOException e)
		{
			System.err.printf("Unable to migrate scores from %s to %s: %s%n",
				legacyFile, destination, e.getMessage());
		}
	}

	public boolean readFile()
	{
		List<ScoreLine> scores = new ArrayList<>();
		try (BufferedReader reader = Files.newBufferedReader(filePath, StandardCharsets.UTF_8))
		{
			String line;
			while ((line = reader.readLine()) != null)
			{
				ScoreLine score = parseLine(line);
				if (score != null)
				{
					scores.add(score);
				}
			}
		}
		catch (NoSuchFileException ignored)
		{
			// A missing score file is the normal first-run state.
		}
		catch (IOException e)
		{
			System.err.printf("Unable to read scores from %s: %s%n", filePath, e.getMessage());
			return false;
		}

		scores.sort(Comparator.comparingLong(ScoreLine::score).reversed());
		if (scores.size() > MAX_SCORES)
		{
			scores = new ArrayList<>(scores.subList(0, MAX_SCORES));
		}
		while (scores.size() < MAX_SCORES)
		{
			scores.add(new ScoreLine(0, "------"));
		}
		topScores.clear();
		topScores.addAll(scores);
		return true;
	}

	private void resetTopScores()
	{
		for (int i = 0; i < MAX_SCORES; i++)
		{
			topScores.add(new ScoreLine(0, "------"));
		}
	}

	private static ScoreLine parseLine(String line)
	{
		int separator = line.indexOf('\t');
		if (separator < 0)
		{
			return null;
		}

		try
		{
			long score = Long.parseLong(line.substring(0, separator).trim());
			String name = line.substring(separator + 1).strip();
			return score < 0 || name.isEmpty() ? null : new ScoreLine(score, name);
		}
		catch (NumberFormatException e)
		{
			return null;
		}
	}

	public void updateCurrentScore(long points)
	{
		try
		{
			currentScore = Math.max(0, Math.addExact(currentScore, points));
		}
		catch (ArithmeticException e)
		{
			currentScore = points > 0 ? Long.MAX_VALUE : 0;
		}
	}

	public long getCurrentScore()
	{
		return currentScore;
	}

	public void resetScore()
	{
		currentScore = 0;
	}

	public long getScoreAt(int position)
	{
		if (position < 0 || position >= topScores.size())
		{
			return -1;
		}
		return topScores.get(position).score();
	}

	public String getNameAt(int position)
	{
		if (position < 0 || position >= topScores.size())
		{
			return "";
		}
		return topScores.get(position).name();
	}

	public boolean save(String name)
	{
		if (!readFile())
		{
			return false;
		}
		boolean newHighScore = currentScore > topScores.get(MAX_SCORES - 1).score();
		if (newHighScore)
		{
			topScores.remove(MAX_SCORES - 1);
			topScores.add(new ScoreLine(currentScore, normalizeName(name)));
			topScores.sort(Comparator.comparingLong(ScoreLine::score).reversed());
		}

		List<String> lines = topScores.stream()
			.map(score -> score.score() + "\t" + score.name())
			.toList();
		try
		{
			Path parent = filePath.toAbsolutePath().getParent();
			if (parent != null)
			{
				Files.createDirectories(parent);
			}
			Files.write(filePath, lines, StandardCharsets.UTF_8);
			return newHighScore;
		}
		catch (IOException e)
		{
			System.err.printf("Unable to save scores to %s: %s%n", filePath, e.getMessage());
			return false;
		}
	}

	private static String normalizeName(String name)
	{
		if (name == null || name.isBlank())
		{
			return "Unknown";
		}
		return name.replace('\t', ' ').replace('\n', ' ').replace('\r', ' ').strip();
	}

	public String getScores()
	{
		StringBuilder scores = new StringBuilder();
		scores.append(String.format(Locale.ROOT, "%9s%6s%10s%n", "Score  ", "", "Name  "));
		scores.append(String.format(Locale.ROOT, "%9s%6s%10s%n", "---------", "", "----------"));
		for (ScoreLine score : topScores)
		{
			scores.append(String.format(Locale.ROOT, "%9d%6s%10s%n", score.score(), "", score.name()));
		}
		return scores.toString();
	}
}
