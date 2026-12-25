package lab1.presentation.cli

import lab1.application.AccessResult
import lab1.application.CheckAccessUseCase
import lab1.application.DenyReason

class CliApplication(
    private val arguments: CliArgumentsParser,
    private val help: HelpPrinter,
    private val checkAccess: CheckAccessUseCase
) {
    fun execute(args: Array<String>): Int {
        if (args.any { it == "-h" || it == "--help" }) {
            help.print()
            return ExitCodeMapper.HELP
        }

        val request = try {
            arguments.parse(args)
        } catch (_: CliArgumentsParser.InvalidArguments) {
            return ExitCodeMapper.INVALID_ARGUMENTS
        }
        if (request == null) {
            help.print()
            return ExitCodeMapper.toCode(AccessResult.Denied(DenyReason.BAD_FORMAT))
        }
        return ExitCodeMapper.toCode(checkAccess.execute(request))
    }
}
