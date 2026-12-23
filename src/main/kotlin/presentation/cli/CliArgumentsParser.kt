package lab1.presentation.cli

import lab1.application.AccessRequest

class CliArgumentsParser {
    fun parse(args: Array<String>): AccessRequest? {
        val values = mutableMapOf<String, String>()
        val arguments = args.iterator()
        while (arguments.hasNext()) {
            val name = optionNames[arguments.next()] ?: throw InvalidArguments()
            if (!arguments.hasNext() || name in values) throw InvalidArguments()
            val value = arguments.next()
            if (name == "volume" && value.toIntOrNull() == null) throw InvalidArguments()
            values[name] = value
        }

        return AccessRequest(
            values["login"] ?: return null,
            values["password"] ?: return null,
            values["action"] ?: return null,
            values["resource"] ?: return null,
            values["volume"]?.toInt() ?: return null
        )
    }

    internal class InvalidArguments : IllegalArgumentException()

    private companion object {
        val optionNames = mapOf(
            "-l" to "login", "--login" to "login",
            "-p" to "password", "--password" to "password",
            "-a" to "action", "--action" to "action",
            "-r" to "resource", "--resource" to "resource",
            "-v" to "volume", "--volume" to "volume"
        )
    }
}
