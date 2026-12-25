package lab1

import kotlin.system.exitProcess
import lab1.application.CheckAccessUseCase
import lab1.infrastructure.jdbc.DatabaseFailure
import lab1.infrastructure.jdbc.H2File
import lab1.infrastructure.jdbc.JdbcReadSession
import lab1.infrastructure.jdbc.JdbcResourceRepository
import lab1.infrastructure.jdbc.JdbcUserRepository
import lab1.infrastructure.security.SecureRandomSaltGenerator
import lab1.infrastructure.security.Sha256PasswordHasher
import lab1.presentation.cli.CliApplication
import lab1.presentation.cli.CliArgumentsParser
import lab1.presentation.cli.ExitCodeMapper
import lab1.presentation.cli.HelpPrinter

fun main(args: Array<String>) {
    val database = H2File(System.getenv("LAB_DB_PATH") ?: "data/access")
    val code = try {
        JdbcReadSession(database::connect).use { session ->
            val checkAccess = CheckAccessUseCase(
                JdbcUserRepository(session),
                JdbcResourceRepository(session),
                Sha256PasswordHasher(SecureRandomSaltGenerator())
            )
            CliApplication(CliArgumentsParser(), HelpPrinter(System.out), checkAccess).execute(args)
        }
    } catch (_: DatabaseFailure.Connection) {
        ExitCodeMapper.DATABASE_CONNECTION_ERROR
    } catch (_: DatabaseFailure.Query) {
        ExitCodeMapper.DATABASE_QUERY_ERROR
    }
    exitProcess(code)
}
