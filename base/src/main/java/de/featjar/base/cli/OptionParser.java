/*
 * Copyright (C) 2026 FeatJAR-Development-Team
 *
 * This file is part of FeatJAR-base.
 *
 * base is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 3.0 of the License,
 * or (at your option) any later version.
 *
 * base is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with base. If not, see <https://www.gnu.org/licenses/>.
 *
 * See <https://github.com/FeatureIDE/FeatJAR-base> for further information.
 */
package de.featjar.base.cli;

import de.featjar.base.FeatJAR;
import de.featjar.base.FeatJAR.Configuration;
import de.featjar.base.data.Problem;
import de.featjar.base.data.Problem.Severity;
import de.featjar.base.data.Result;
import de.featjar.base.log.CallerFormatter;
import de.featjar.base.log.IndentStringBuilder;
import de.featjar.base.log.Log;
import de.featjar.base.log.Log.Verbosity;
import de.featjar.base.log.TimeStampFormatter;
import de.featjar.base.log.VerbosityFormatter;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Properties;
import java.util.stream.Collectors;

/**
 * Parses a list of arguments against a given list of {@link Option options}.
 * Fills a map assigning a value to the given options.
 *
 * @author Elias Kuiter
 * @author Sebastian Krieter
 */
public class OptionParser {

    private final List<Option<?>> options;

    private final List<String> originalCommandLineArguments;

    private final LinkedHashMap<String, Object> properties = new LinkedHashMap<>();

    /**
     * Creates a new option parser.
     *
     * @param arguments the arguments
     */
    public OptionParser(String... arguments) {
        this(List.of(arguments));
    }

    /**
     * Creates a new option parser.
     *
     * @param arguments the arguments
     */
    public OptionParser(List<String> arguments) {
        this.originalCommandLineArguments = new ArrayList<>(arguments);
        this.options = new ArrayList<>();
    }

    /**
     * Creates a new option parser.
     *
     * @param options the list of options
     * @param arguments the arguments
     */
    public OptionParser(List<Option<?>> options, String... arguments) {
        this(options, List.of(arguments));
    }

    /**
     * Creates a new option parser.
     *
     * @param options the list of options
     * @param arguments the arguments
     */
    public OptionParser(List<Option<?>> options, List<String> arguments) {
        this.originalCommandLineArguments = new ArrayList<>(arguments);
        this.options = new ArrayList<>(options);
    }

    /**
     * Parses the arguments from the command line and in specified configuration files.
     *
     * @return the list problems occurred during parsing.
     */
    public List<Problem> parseArguments() {
        List<Problem> problemList = new ArrayList<>();
        properties.clear();

        LinkedList<String> arguments = new LinkedList<>(originalCommandLineArguments);

        try {
            if (arguments.isEmpty()) {
                addProblem(problemList, Severity.ERROR, "No arguments provided");
                return problemList;
            }
            parseBareCommand(arguments, problemList);
            if (Problem.containsError(problemList)) {
                return problemList;
            }

            parseConfigurationFiles(arguments, problemList);
            if (Problem.containsError(problemList)) {
                return problemList;
            }

            parseCommand(arguments, problemList);
            if (Problem.containsError(problemList)) {
                return problemList;
            }

            getCommand().ifPresent(c -> addOptions(c.getOptions()));
            parseRemainingArguments(arguments, problemList);

        } finally {
            addDefaultValues();
        }
        return problemList;
    }

    private void addDefaultValues() {
        for (Option<?> option : options) {
            String optionName = option.getName();
            if (!properties.containsKey(optionName)) {
                properties.put(optionName, option.getDefaultValue().orElse(null));
            }
        }
    }

    private void parseBareCommand(List<String> arguments, List<Problem> problemList) {
        if (arguments.get(0).startsWith("--")) {
            return;
        }
        String argument = arguments.remove(0);
        Result<ICommand> command = Commands.getCommandByName(argument);
        if (command.isPresent()) {
            properties.put(FeatJAROptions.COMMAND_OPTION.getName(), command.get());
        } else {
            problemList.addAll(command.getProblems());
            return;
        }

        if (!(command.get() instanceof IMultiCommand<?> multiCommand) || arguments.isEmpty()) {
            return;
        }

        if (arguments.get(0).startsWith("--")) {
            addProblem(problemList, Severity.WARNING, "No sub-command provided");
            return;
        }

        argument = arguments.remove(0);
        Result<?> subcommand = Commands.getSubCommandByName(multiCommand, argument);
        if (subcommand.isPresent()) {
            properties.put(FeatJAROptions.COMMAND_OPTION.getName(), subcommand.get());
        } else {
            problemList.addAll(subcommand.getProblems());
        }
    }

    private void parseCommand(LinkedList<String> arguments, List<Problem> problemList) {
        int commandIndex = arguments.indexOf("--" + FeatJAROptions.COMMAND_OPTION.getName());
        if (commandIndex >= 0) {
            int argumentIndex = commandIndex + 1;
            if (argumentIndex >= arguments.size()) {
                addProblem(
                        problemList,
                        Severity.ERROR,
                        "Option %s is supplied without value, but a value is required",
                        FeatJAROptions.COMMAND_OPTION.getName());
                return;
            }
            parseOption(FeatJAROptions.COMMAND_OPTION, arguments.get(argumentIndex), problemList);
            Result<ICommand> command = getResult(FeatJAROptions.COMMAND_OPTION);
            if (command.isEmpty()) {
                problemList.addAll(command.getProblems());
                return;
            }
            arguments.subList(commandIndex, commandIndex + 2).clear();
        }
    }

    private void parseConfigurationFiles(List<String> arguments, List<Problem> problemList) {
        int optionIndex = arguments.indexOf("--" + FeatJAROptions.CONFIGURATION_OPTION.getName());
        if (optionIndex >= 0) {
            int argumentIndex = optionIndex + 1;
            if (argumentIndex >= arguments.size()) {
                addProblem(
                        problemList,
                        Severity.ERROR,
                        "Option %s is supplied without value, but a value is required",
                        FeatJAROptions.CONFIGURATION_OPTION.getName());
                return;
            }
            parseOption(FeatJAROptions.CONFIGURATION_OPTION, arguments.get(argumentIndex), problemList);
            Result<List<Path>> optionValue = getResult(FeatJAROptions.CONFIGURATION_OPTION);
            if (optionValue.isEmpty()) {
                problemList.addAll(optionValue.getProblems());
                return;
            }
            arguments.subList(optionIndex, optionIndex + 2).clear();

            for (Path configPath : optionValue.get()) {
                final Properties properties = new Properties();
                try (InputStream input = Files.newInputStream(configPath)) {
                    properties.load(input);
                } catch (IOException e) {
                    addProblem(
                            problemList, Severity.ERROR, "Could not load configuration file %s", configPath.toString());
                    continue;
                }
                try {
                    for (Entry<Object, Object> propertyEntry : properties.entrySet()) {
                        arguments.add("--" + propertyEntry.getKey().toString());
                        arguments.add(propertyEntry.getValue().toString());
                    }
                } catch (final Exception e) {
                    problemList.add(new Problem(e));
                    continue;
                }
            }
        }
    }

    private void parseRemainingArguments(LinkedList<String> arguments, List<Problem> problemList) {
        ListIterator<String> listIterator = arguments.listIterator();
        while (listIterator.hasNext()) {
            String argument = listIterator.next();
            if (!argument.matches("--\\w[-\\w]*")) {
                addProblem(problemList, Severity.WARNING, "Ignoring unrecognized argument %s", argument);
                continue;
            }

            String optionName = argument.substring(2);
            Optional<Option<?>> optionalOption =
                    options.stream().filter(o -> o.getName().equals(optionName)).findFirst();
            if (!optionalOption.isPresent()) {
                addProblem(problemList, Severity.WARNING, "Ignoring unrecognized option %s", argument);
                continue;
            }

            Option<?> option = optionalOption.get();
            if (option.equals(FeatJAROptions.CONFIGURATION_OPTION)) {
                listIterator.remove();
                listIterator.next();
                listIterator.remove();
                continue;
            }

            if (properties.containsKey(optionName)) {
                addProblem(problemList, Severity.WARNING, "Ignoring multiple occurences of argument %s", optionName);
                listIterator.remove();
                if (listIterator.hasNext()) {
                    String next = listIterator.next();
                    if (option instanceof Flag) {
                        if (option.parse(next).isPresent()) {
                            listIterator.remove();
                        } else {
                            listIterator.previous();
                        }
                    } else {
                        listIterator.remove();
                    }
                }
                continue;
            }

            if (option instanceof Flag) {
                listIterator.remove();
                if (listIterator.hasNext()) {
                    Result<Boolean> parse = ((Flag) option).parse(listIterator.next());
                    if (parse.isPresent()) {
                        properties.put(optionName, parse.get());
                        listIterator.remove();
                    } else {
                        properties.put(optionName, Boolean.TRUE);
                        listIterator.previous();
                    }
                } else {
                    properties.put(optionName, Boolean.TRUE);
                }
                continue;
            }

            listIterator.remove();
            if (!listIterator.hasNext()) {
                addProblem(
                        problemList,
                        option.getDefaultArgument().isPresent() ? Severity.WARNING : Severity.ERROR,
                        "Option %s is supplied without value, but a value is required%s",
                        option.getName(),
                        option.getDefaultArgument()
                                .map(arg -> ", using default value (" + arg + ")")
                                .orElse(""));
                continue;
            }
            String nextArgument = listIterator.next();
            if (nextArgument.matches("--\\w+")) {
                listIterator.previous();
                addProblem(
                        problemList,
                        option.getDefaultArgument().isPresent() ? Severity.WARNING : Severity.ERROR,
                        "Option %s is supplied without value, but a value is required%s",
                        option.getName(),
                        option.getDefaultArgument()
                                .map(arg -> ", using default value (" + arg + ")")
                                .orElse(""));
                continue;
            }
            listIterator.remove();
            parseOption(option, nextArgument, problemList);
        }
    }

    private boolean addProblem(List<Problem> problemList, Severity severity, String message, Object... arguments) {
        return problemList.add(new Problem(String.format(message, arguments), severity));
    }

    public <T> List<Problem> parseOption(Option<T> option, String value) {
        List<Problem> problemList = new ArrayList<>();
        parseOption(option, value, problemList);
        return problemList;
    }

    private <T> void parseOption(Option<T> option, String nextArgument, List<Problem> problemList) {
        properties.put(
                option.getName(),
                parseArgument(option, nextArgument, problemList)
                        .orGet(option::getDefaultValue)
                        .orElse(null));
    }

    private <T> Result<T> parseArgument(Option<T> option, String nextArgument, List<Problem> problemList) {
        if (!option.validateArgument(nextArgument)) {
            addProblem(
                    problemList,
                    option.getDefaultArgument().isPresent() ? Severity.WARNING : Severity.ERROR,
                    "Invalid argument %s for option %s%s",
                    nextArgument,
                    option.getName(),
                    option.getDefaultArgument()
                            .map(arg -> ", using default value (" + arg + ")")
                            .orElse(""));
            return Result.empty();
        }

        Result<T> parseResult = option.parse(nextArgument);
        if (parseResult.isEmpty()) {
            problemList.addAll(parseResult.getProblems());
            addProblem(
                    problemList,
                    option.getDefaultArgument().isPresent() ? Severity.WARNING : Severity.ERROR,
                    "Could not parse argument %s for option %s%s%s",
                    nextArgument,
                    option.getName(),
                    option.getDefaultArgument()
                            .map(arg -> ", using default value (" + arg + ")")
                            .orElse(""),
                    option.getPossibleArguments()
                            .map(list -> " (possible values: " + list.stream().collect(Collectors.joining(",")) + ")")
                            .orElse(""));
            return Result.empty();
        }

        return parseResult;
    }

    /**
     * {@return the parsed value for the given option as a result object}
     * If no value could be parsed, the result will contain the default value of the option.
     * Returns an empty Result, if no value could be parsed and no default value exists.
     *
     * @param <T> the type of the parsed value
     * @param option the option
     */
    @SuppressWarnings("unchecked")
    public <T> Result<T> getResult(Option<T> option) {
        T optionValue = (T) properties.get(option.getName());
        return optionValue != null
                ? Result.of(optionValue)
                : Result.empty(new IllegalArgumentException(
                        String.format("Argument <%s> is required, but was not set", option.getName())));
    }

    /**
     * {@return the parsed value for the given option}
     * If no value could be parsed, returns the default value of the option.
     * Throws a {@link NullPointerException} if no value was set and no default value exists.
     *
     * @param <T> the type of the parsed value
     * @param option the option
     */
    @SuppressWarnings("unchecked")
    public <T> T get(Option<T> option) {
        T optionValue = (T) properties.get(option.getName());
        if (optionValue == null) {
            throw new IllegalArgumentException(
                    String.format("Argument <%s> is required, but was not set", option.getName()));
        }
        return optionValue;
    }

    /**
     * {@return the commands supplied in this option input}
     */
    public Result<ICommand> getCommand() {
        return getResult(FeatJAROptions.COMMAND_OPTION);
    }

    /**
     * {@return the general options of this option input}
     */
    public List<Option<?>> getOptions() {
        return Collections.unmodifiableList(options);
    }

    /**
     * Add options to this list to allow parsing arguments.
     *
     * @param options the options to add
     * @return this option list
     */
    public OptionParser addOptions(List<Option<?>> options) {
        this.options.addAll(options);
        return this;
    }

    /**
     * {@return the general command-line interface help}
     *
     * @see #printHelp(ICommand)
     */
    public static String printHelp() {
        return printHelp(null);
    }

    /**
     * {@return the command-line interface help}
     * @param command print options specific to this command
     */
    public static String printHelp(ICommand command) {
        IndentStringBuilder sb = new IndentStringBuilder();
        printGeneralOptions(sb);
        sb.appendLine();

        if (command == null) {
            printAvailableCommands(sb);
        } else {
            printCommandHelp(sb, command);
        }

        return sb.toString();
    }

    /**
     * {@return the commands currently available as a string}
     */
    public static String printAvailableCommands() {
        IndentStringBuilder sb = new IndentStringBuilder();
        printAvailableCommands(sb);
        return sb.toString();
    }

    /**
     * {@return the commands currently available as a string}
     * @param command print options specific to this command
     */
    public static String printCommandHelp(ICommand command) {
        IndentStringBuilder sb = new IndentStringBuilder();
        printCommandHelp(sb, command);
        return sb.toString();
    }

    private static void printGeneralOptions(IndentStringBuilder sb) {
        sb.appendLine(String.format(
                        "Usage: java -jar %s [<command> | --command <classpath>] [--<flag> | --<option> <value>]...",
                        FeatJAR.LIBRARY_NAME))
                .appendLine()
                .appendLine("General options:");
        sb.addIndent();
        printOptions(sb, Options.getAllOptions(FeatJAROptions.class));
        printOptions(sb, Options.getAllOptions(LogOptions.class));
        sb.removeIndent();
    }

    private static void printCommandHelp(IndentStringBuilder sb, ICommand command) {
        sb.appendLine(String.format("Help for %s", command.getIdentifier())).addIndent();
        sb.appendLine(command.getDescription().orElse(""));

        List<Option<?>> options = new ArrayList<>(command.getOptions());
        if (!options.isEmpty()) {
            Collections.sort(options, Comparator.comparing(Option::getArgumentName));
            sb.appendLine();
            sb.appendLine(String.format("Options of command %s:", command.getIdentifier()));
            sb.addIndent();
            printOptions(sb, options);
            sb.removeIndent();
        }
        if (command instanceof IMultiCommand<?> multiCommand) {
            sb.appendLine();
            sb.append("Available sub-commands:");
            sb.appendLine();
            sb.addIndent();
            multiCommand.getSubCommands().stream().map(ISubCommand::getSubName).forEach(name -> {
                sb.append(name);
                sb.appendLine();
            });
            sb.removeIndent();
        }
    }

    private static void printOptions(IndentStringBuilder sb, List<Option<?>> options) {
        for (Option<?> option : options) {
            sb.appendLine(String.format(
                    "%s %s", //
                    option.getArgumentName(), //
                    option.getArgumentPlaceHolder()));
            sb.addIndent();
            option.getDescription().ifPresent(description -> sb.appendLine(description));
            option.getPossibleArguments()
                    .ifPresent(possibleArguments -> sb.appendLine(
                            "possible: " + possibleArguments.stream().collect(Collectors.joining("|"))));
            option.getDefaultArgument().ifPresent(defaultValue -> sb.appendLine("default:  " + defaultValue));
            sb.removeIndent();
        }
    }

    private static void printAvailableCommands(IndentStringBuilder sb) {
        List<ICommand> commands = FeatJAR.extensionPoint(Commands.class).getExtensions();
        if (commands.isEmpty()) {
            sb.append(String.format(
                    "No commands are available. You can register commands in an extensions.xml file when building %s.",
                    FeatJAR.LIBRARY_NAME));
            sb.appendLine();
        } else {
            sb.append("The following commands are available:").appendLine().addIndent();
            ArrayList<ICommand> commandList = new ArrayList<>(commands);
            Collections.sort(
                    commandList, Comparator.comparing(c -> c.getShortName().orElse("") + c.getIdentifier()));
            for (final ICommand c : commandList) {
                sb.appendLine(String.format(
                                "%s: %s", //
                                c.getShortName().orElse(c.getIdentifier()), //
                                c.getDescription().orElse("")))
                        .addIndent()
                        .appendLine(String.format("(Classpath: %s)", c.getIdentifier()))
                        .removeIndent();
            }
        }
    }

    /**
     * {@return a @link Configuration} instance build from the provided options}
     */
    public Configuration getConfiguration() {
        final Configuration configuration = FeatJAR.configure();
        getResult(LogOptions.INFO_FILE_OPTION)
                .ifPresent(p -> logToFile(configuration, p, LogOptions.LOG_INFO_FILE_OPTION));
        getResult(LogOptions.ERROR_FILE_OPTION)
                .ifPresent(p -> logToFile(configuration, p, LogOptions.LOG_ERROR_FILE_OPTION));
        if (get(LogOptions.QUIET_OPTION)) {
            if (get(LogOptions.PROGRESS_OPTION)) {
                configuration.useProgressThread = true;
                configuration.logConfig.logToSystemOut(Log.Verbosity.MESSAGE, Log.Verbosity.PROGRESS);
            } else {
                configuration.logConfig.logToSystemOut(Log.Verbosity.MESSAGE);
            }
        } else if (get(LogOptions.DEBUG_OPTION)) {
            if (get(LogOptions.PROGRESS_OPTION)) {
                configuration.useProgressThread = true;
                configuration.logConfig.logToSystemOut(
                        Log.Verbosity.MESSAGE, Log.Verbosity.INFO, Log.Verbosity.DEBUG, Log.Verbosity.PROGRESS);
            } else {
                configuration.logConfig.logToSystemOut(Log.Verbosity.MESSAGE, Log.Verbosity.INFO, Log.Verbosity.DEBUG);
            }
            configuration
                    .logConfig
                    .logToSystemErr(Log.Verbosity.WARNING, Log.Verbosity.ERROR)
                    .setPrintStacktrace(true)
                    .addFormatter(new TimeStampFormatter())
                    .addFormatter(new VerbosityFormatter())
                    .addFormatter(new CallerFormatter());
        } else {
            configuration.useProgressThread = get(LogOptions.PROGRESS_OPTION);
            configuration
                    .logConfig
                    .logToSystemOut(get(LogOptions.LOG_INFO_OPTION).toArray(new Log.Verbosity[0]))
                    .logToSystemErr(get(LogOptions.LOG_ERROR_OPTION).toArray(new Log.Verbosity[0]))
                    .setPrintStacktrace(get(LogOptions.STACKTRACE_OPTION))
                    .addFormatter(new TimeStampFormatter())
                    .addFormatter(new VerbosityFormatter());
        }
        return configuration;
    }

    private void logToFile(Configuration configuration, Path path, Option<List<Verbosity>> verbosities) {
        try {
            configuration.logConfig.logToFile(path, get(verbosities).toArray(new Log.Verbosity[0]));
        } catch (FileNotFoundException e) {
            FeatJAR.log().error(e);
        }
    }

    /**
     * {@return whether this option input requests help information}
     */
    public boolean isHelp() {
        return getResult(FeatJAROptions.HELP_OPTION).orElse(Boolean.FALSE);
    }

    /**
     * {@return whether this option input requests version information}
     */
    public boolean isVersion() {
        return getResult(FeatJAROptions.VERSION_OPTION).orElse(Boolean.FALSE);
    }

    /**
     * {@return whether the given option has a custom value}
     * @param option the option
     */
    public boolean has(Option<?> option) {
        return properties.get(option.getName()) != null;
    }
}
