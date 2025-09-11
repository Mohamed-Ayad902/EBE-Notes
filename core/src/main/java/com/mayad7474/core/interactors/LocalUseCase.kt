package com.mayad7474.core.interactors

import com.mayad7474.core.exceptions.NotesExceptions
import com.mayad7474.core.Resource
import com.mayad7474.core.exceptions.toNotesException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch

abstract class LocalUseCase<Domain, in Body> : UseCase<Domain, Body>() {

    protected abstract fun executeLocalDS(body: Body? = null): Flow<Domain>

    /**
     * Convenience method for UI: collects the flow and delivers each Resource to the callback
     * on the Main dispatcher.
     */
    override operator fun invoke(
        scope: CoroutineScope, body: Body?, multipleInvoke: Boolean,
        onResult: (Resource<Domain>) -> Unit,
    ) {
        scope.launch(Dispatchers.Main) {
            if (multipleInvoke.not())
                onResult.invoke(Resource.loading())

            runFlow(executeLocalDS(body), body, onResult).collect {
                onResult.invoke(invokeSuccessState(it, body))

                if (multipleInvoke.not())
                    onResult.invoke(Resource.loading(false))
            }
        }
    }

    /**
     * Primary entrypoint returning a Flow of Resource<Domain>.
     * Emits Loading, then Success for items emitted by `buildFlow`, or Failure on exception.
     */
    override operator fun invoke(body: Body?, multipleInvoke: Boolean): Flow<Resource<Domain>> =
        channelFlow {
            if (multipleInvoke.not())
                send(Resource.loading())

            runFlow(executeLocalDS(body), body) {
                send(it)
            }.collect {
                send(invokeSuccessState(it, body))

                if (multipleInvoke.not())
                    send(Resource.loading(false))
            }
        }

    override fun validateResponseModel(domain: Domain, body: Body?): Resource<Domain>? = null

    override suspend fun validateFailureResponse(
        exception: NotesExceptions, body: Body?,
    ): Resource<Domain>? = null

    override suspend fun <M> runFlow(
        requestExecution: Flow<M>, body: Body?, onResult: suspend (Resource<Domain>) -> Unit,
    ): Flow<M> = requestExecution.catch { e ->
        val failureResource = e.toNotesException()

        onResult.invoke(invokeFailureState(failureResource, body))
        onResult.invoke(Resource.loading(false))
    }.apply {
        if (runFlowInsideIODisputer())
            flowOn(Dispatchers.IO)
    }
}