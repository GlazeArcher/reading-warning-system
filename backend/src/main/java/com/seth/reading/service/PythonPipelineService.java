package com.seth.reading.service;

import com.seth.reading.entity.PythonTaskResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class PythonPipelineService {

    @Value("${python.executable}")
    private String pythonExecutable;

    @Value("${python.script.path}")
    private String pythonScriptPath;

    @Value("${python.working-dir}")
    private String workingDir;

    private final AtomicBoolean running = new AtomicBoolean(false);

    public PythonTaskResult runPipeline() {
        long start = System.currentTimeMillis();
        PythonTaskResult result = new PythonTaskResult();

        if (!running.compareAndSet(false, true)) {
            result.setSuccess(false);
            result.setExitCode(-2);
            result.setDurationMs(0L);
            result.setMessage("智能分析正在执行，请勿重复提交");
            result.setOutput("");
            return result;
        }

        try {
            Path workDirPath = Paths.get(workingDir).toAbsolutePath().normalize();
            Path pythonPath = resolvePath(workDirPath, pythonExecutable);
            Path scriptPath = resolvePath(workDirPath, pythonScriptPath);

            if (!Files.isDirectory(workDirPath)) {
                throw new IllegalStateException("Python 工作目录不存在：" + workDirPath);
            }
            if (!Files.isRegularFile(pythonPath)) {
                throw new IllegalStateException("Python 解释器不存在：" + pythonPath);
            }
            if (!Files.isRegularFile(scriptPath)) {
                throw new IllegalStateException("Python 分析脚本不存在：" + scriptPath);
            }

            ProcessBuilder processBuilder = new ProcessBuilder(
                    pythonPath.toString(),
                    scriptPath.toString()
            );

            processBuilder.directory(new File(workDirPath.toString()));
            processBuilder.redirectErrorStream(true);
            processBuilder.environment().put("PYTHONIOENCODING", "utf-8");

            Process process = processBuilder.start();

            StringBuilder outputBuilder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8)
            )) {
                String line;
                while ((line = reader.readLine()) != null) {
                    outputBuilder.append(line).append(System.lineSeparator());
                }
            }

            int exitCode = process.waitFor();
            long duration = System.currentTimeMillis() - start;

            result.setExitCode(exitCode);
            result.setDurationMs(duration);
            result.setOutput(outputBuilder.toString());

            if (exitCode == 0) {
                result.setSuccess(true);
                result.setMessage("Python 智能分析执行成功");
            } else {
                result.setSuccess(false);
                result.setMessage("Python 智能分析执行失败");
            }
        } catch (Exception e) {
            long duration = System.currentTimeMillis() - start;
            result.setSuccess(false);
            result.setExitCode(-1);
            result.setDurationMs(duration);
            result.setMessage("执行异常：" + e.getMessage());
            result.setOutput("");
        } finally {
            running.set(false);
        }

        return result;
    }

    private Path resolvePath(Path workingDirectory, String configuredPath) {
        Path path = Paths.get(configuredPath);
        return path.isAbsolute() ? path.normalize() : workingDirectory.resolve(path).normalize();
    }
}
