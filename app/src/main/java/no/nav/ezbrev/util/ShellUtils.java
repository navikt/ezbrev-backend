package no.nav.ezbrev.util;

import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import no.nav.ezbrev.pdf.PdfConstants;
import org.apache.commons.exec.CommandLine;
import org.apache.commons.exec.DefaultExecutor;
import org.apache.commons.exec.ExecuteWatchdog;
import org.apache.commons.exec.PumpStreamHandler;
import org.apache.commons.io.IOUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;
import java.nio.file.attribute.BasicFileAttributeView;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Helper class for Shellcommands and file operations
 *
 * @author Andreas Berg Skomedal, Visma Consulting.
 */
@Component
@Slf4j
public class ShellUtils {


	private Runtime runtime = Runtime.getRuntime();
	public static final Path SHELL_WORKDIR = Paths.get(PdfConstants.WORK_DIR, "shell_workdir");


	public byte[] runcommand(String command, String[] args, InputStream inputStream, int timeout) {
	    log.info(SHELL_WORKDIR.toString());
		ExecuteWatchdog watchdog = new ExecuteWatchdog(timeout);
		String errMsg = null;
		try (ByteArrayOutputStream out = new ByteArrayOutputStream();
		     ByteArrayOutputStream err = new ByteArrayOutputStream()) {

			CommandLine cmdLine = new CommandLine(command);
			cmdLine.addArguments(args);

			DefaultExecutor executor = new DefaultExecutor();

			executor.setStreamHandler(new PumpStreamHandler(out, err, inputStream));
			executor.setWatchdog(watchdog);

			try {
				log.info("Executing command: "+cmdLine);
				executor.execute(cmdLine);
			} catch (Exception e) {
				errMsg = err.toString();
				throw e;
			}

			return out.toByteArray();
		} catch (Exception e) {
			return handleException(watchdog, errMsg, e);
		}
	}

	private byte[] handleException(ExecuteWatchdog watchdog, String errMsg, Exception e) {
		if (watchdog.killedProcess()) {
			throw new RuntimeException("Prosessen brukte for lang tid", e);
		} else {
			throw new RuntimeException(String.format("Noe gikk galt: stderr:%s exception:%s", errMsg, e), e);
		}
	}

    /**
     * Execute a string command
     *
     * @param command       the command
     * @param errorCallback callback for if the command failed
     */
	public void runcommand(String command, ErrorCallback errorCallback) {
		try {
			log.info("Running command: " + command);
			Process p = runtime.exec(command);
			p.waitFor();

			String stdOut = IOUtils.toString(p.getInputStream());
			String stdErr = IOUtils.toString(p.getErrorStream());
			if (stdOut.length() > 0) {
				log.error("stdout: {}", stdOut);
			}
			if (p.exitValue() != 0 || stdErr.length() > 0) {
				log.error("stderr: {}, stdOut: {} exitvalue: {}", stdErr, stdOut, p.exitValue());
				//errorCallback.error(stdErr, p.exitValue());
			}
		} catch (IOException | InterruptedException e) {
			throw new RuntimeException("command failed", e);
		}
	}

	/**
	 * Execute a string command, convenince overlaod for no specific errorhandling
	 *
	 * @param command the command
	 */
	public void runcommand(final String command) {
		runcommand(command, (errormsg, exitCode) -> {
			if (exitCode == 0) {
				return;
			}
			throw new RuntimeException(
					String.format("Error calling '%s', exitCode: %d, error: %s", command, exitCode, errormsg));
		});
	}

	/**
	 * If path is a directory checks if it can be written to
	 * If path is a file checks if it's parent directory can be written to
	 *
	 * @param paths list Paths
	 */
	public void checkWrite(Path... paths) {
		for (Path path : paths) {
			Assert.notNull(path, "path null");
			if (Files.isDirectory(path)) {
				testWriteDirectory(path);
			} else {
				testWriteDirectory(path.getParent());
			}
		}
	}

	private void testWriteDirectory(Path path) {
		Assert.notNull(path, "path null");
		if (!Files.isWritable(path)) {
			throw new RuntimeException("can't write to " + path.toString());
		}
	}

	/**
	 * Test if the tempfolder/workdir is writable
	 */
	public void checkWrite() {
		checkWrite(SHELL_WORKDIR);
	}

	/**
	 * checks if a file can be read
	 *
	 * @param paths the Paths
	 */
	public void checkRead(Path... paths) {
		for (Path path : paths) {
			Assert.notNull(path, "path null");

			if (!Files.exists(path)) {
				throw new IllegalArgumentException("file doesn't exist " + path.toString());
			}
			if (!Files.isReadable(path)) {
				throw new RuntimeException("file can't read " + path.toString());
			}
		}
	}

	/**
	 * Delete paths in tempdir
	 *
	 * @param paths the Paths
	 */
	public void deleteTmpDir(Path... paths) {
		for (Path path : paths) {
			Assert.notNull(path, "path null");

			assertFolderIsInWorkDir(path);
			if (!Files.exists(path)) {
				continue;
			}
			try {
				for (Path file : listDir(path)) {
					if (!file.getFileName().toString().endsWith(".png")) {
						throw new IllegalArgumentException(
								String.format("Unexpected file <%s> found when attempting to delete directory <%s>",
										file.getFileName(), path.getFileName()));
					}
					Files.delete(file);
				}
				Files.delete(path);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
	}

	/**
	 * Get a list of files contained in a directory
	 *
	 * @param path the path
	 * @return the list of files
	 */
	public List<Path> listDir(Path path) {
		Assert.notNull(path, "path null");
		List<Path> list = Lists.newArrayList();
		try (DirectoryStream<Path> stream = Files.newDirectoryStream(path)) {
			for (Path file : stream) {
				list.add(file);
			}
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
		return list;
	}

	/**
	 * Check if a file exists
	 *
	 * @param path the file
	 */
	public void checkExists(Path path) {
		Assert.notNull(path, "path null");
		if (!Files.exists(path)) {
			throw new RuntimeException("file doesn't exist " + path.toString());
		}
	}

	/**
	 * Save a byte array as a file
	 *
	 * @param bytesList list of bytes per file
	 * @return Path of the created file
	 */



	public List<Path> saveToFiles(List<byte[]> bytesList) {
		checkWrite();
		Assert.notNull(bytesList, "bytesList null");
		Assert.isTrue(!bytesList.isEmpty(), "bytesList empty");


		List<Path> paths = new ArrayList<>();
		for (byte[] bytes : bytesList) {
			try {
				Path path = SHELL_WORKDIR.resolve(UUID.randomUUID().toString());
				//File tempDir = com.google.common.io.Files.createTempDir();
				//Path path = tempDir.toPath();
				Files.write(path, bytes, StandardOpenOption.WRITE, StandardOpenOption.CREATE);
				paths.add(path);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
		return paths;
	}

	public Path saveToFile(byte[] bytes){
		Path path = SHELL_WORKDIR.resolve(UUID.randomUUID().toString());
		try {
			Files.write(path, bytes, StandardOpenOption.WRITE, StandardOpenOption.CREATE);
		} catch (IOException e) {
			e.printStackTrace();
		}
		return path;
	}

	/**
	 * Delete a list of path
	 *
	 * @param paths the paths
	 */
	public void delete(Path... paths) {
		delete(Lists.newArrayList(paths));
	}

	/**
	 * Delete a list of path
	 *
	 * @param paths the path
	 */
	public void delete(List<Path> paths) {
		for (Path path : paths) {
			Assert.notNull(path, "path null");

			assertFolderIsInWorkDir(path);
			try {
				Files.deleteIfExists(path);
			} catch (IOException e) {
				throw new RuntimeException(e);
			}
		}
	}

	private void assertFolderIsInWorkDir(Path path) {
		if (!path.startsWith(SHELL_WORKDIR)) {
			throw new RuntimeException("attempted to delete directory not in temp folder");
		}
	}

}
